package com.sportstech.scheduler.service.impl;

import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.SchedulerMetaData;
import org.quartz.Trigger;
import org.quartz.TriggerKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sportstech.config.logging.LogUtil;
import com.sportstech.config.util.AuthUtil;
import com.sportstech.model.common.SchedulerJobInfo;
import com.sportstech.model.common.dto.UpdateSchedulerDTO;
import com.sportstech.scheduler.component.JobScheduleCreator;
import com.sportstech.scheduler.job.CronJob;
import com.sportstech.scheduler.job.SimpleJob;
import com.sportstech.scheduler.repository.SchedulerRepository;
import com.sportstech.scheduler.service.SchedulerJobService;

@Transactional
@Service
public class SchedulerJobServiceImpl implements SchedulerJobService {

	@Autowired
	private Scheduler scheduler;

	@Autowired
	private SchedulerFactoryBean schedulerFactoryBean;

	@Autowired
	private SchedulerRepository schedulerRepository;

	@Autowired
	private ApplicationContext context;

	@Autowired
	private JobScheduleCreator scheduleCreator;

	@Autowired
	private LogUtil log;

	public SchedulerMetaData getMetaData() throws SchedulerException {
		SchedulerMetaData metaData = scheduler.getMetaData();
		return metaData;
	}

	@Override
	public String createScheduler(SchedulerJobInfo scheduleJob) {
		try {
			if (StringUtils.isNotBlank(scheduleJob.getCronExpression())) {
				scheduleJob.setJobClass(CronJob.class.getName());
				scheduleJob.setCronJob(true);
			} else {
				scheduleJob.setJobClass(SimpleJob.class.getName());
				scheduleJob.setCronJob(false);
			}
			if (StringUtils.isBlank(scheduleJob.getJobDataMap().getToken())) {
				scheduleJob.getJobDataMap().setToken(AuthUtil.getAuthToken());
			}
			if (scheduleJob.getId() == null) {
				scheduleNewJob(scheduleJob);
			} else {
				updateScheduleJob(scheduleJob);
			}
		} catch (Exception e) {
			log.error("error in save or update : ", e);
		}
		return "Job Scheduled";
	}

	@Override
	public String updateScheduler(UpdateSchedulerDTO jobInfo) {
		try {
			SchedulerJobInfo oldJobInfo = schedulerRepository
					.findByJobNameAndJobGroup(jobInfo.getJobName(), jobInfo.getJobGroup()).orElseThrow(() -> {
						throw new ResourceNotFoundException(
								String.format("SchedulerJobINfo %s does not exist.", jobInfo.getJobName()));
					});
			oldJobInfo.setJobStatus("RESCHEDULED");
			schedulerRepository.save(oldJobInfo);
			SchedulerJobInfo newJobInfo = SchedulerJobInfo.builder().jobName(oldJobInfo.getJobName())
					.jobGroup(oldJobInfo.getJobGroup()).description(oldJobInfo.getDescription())
					.triggerTopic(oldJobInfo.getTriggerTopic()).jobDataMap(oldJobInfo.getJobDataMap())
					.cronJob(oldJobInfo.getCronJob()).jobClass(oldJobInfo.getJobClass()).build();
			if (!oldJobInfo.getCronJob()) {
				if (Objects.isNull(jobInfo.getStartTime()) || Objects.isNull(jobInfo.getRepeatCount())
						|| Objects.isNull(jobInfo.getRepeatTime())) {
					throw new IllegalArgumentException("Starttime, RepeatCount, RepeatInterval cannot be null");
				} else {
					newJobInfo.setStartTime(jobInfo.getStartTime());
					newJobInfo.setEndTime(jobInfo.getEndTime());
					newJobInfo.setRepeatCount(jobInfo.getRepeatCount());
					newJobInfo.setRepeatTime(jobInfo.getRepeatTime());
				}
			} else {
				if (Objects.isNull(jobInfo.getCronExpression())) {
					throw new IllegalArgumentException("Cron Expression cannot be null");
				} else {
					newJobInfo.setCronExpression(jobInfo.getCronExpression());
				}
			}
			updateScheduleJob(newJobInfo);
		} catch (Exception e) {
			log.error("error in save or update : ", e);
		}
		return "Job Scheduled";
	}

	@Override
	public String deleteJob(String jobName, String jobGroup) {
		try {
			SchedulerJobInfo getJobInfo = schedulerRepository.findByJobNameAndJobGroup(jobName, jobGroup).orElseThrow(() -> {
				throw new ResourceNotFoundException(String.format("SchedulerJobINfo %s does not exist.", jobName));
			});
			getJobInfo.setJobStatus("STOPPED");
			schedulerRepository.save(getJobInfo);
			schedulerFactoryBean.getScheduler().deleteJob(new JobKey(getJobInfo.getJobName(), getJobInfo.getJobGroup()));
		} catch (SchedulerException e) {
			log.error("Failed to delete job - {}", jobName, e);
		}
		return "Scheduled Job Deleted";
	}

	@SuppressWarnings("unchecked")
	private void scheduleNewJob(SchedulerJobInfo jobInfo) {
		try {
			Scheduler scheduler = schedulerFactoryBean.getScheduler();
			JobDetail jobDetail = JobBuilder.newJob((Class<? extends QuartzJobBean>) Class.forName(jobInfo.getJobClass()))
					.withIdentity(jobInfo.getJobName(), jobInfo.getJobGroup()).build();
			if (!scheduler.checkExists(jobDetail.getKey())) {
				jobDetail = scheduleCreator.createJob((Class<? extends QuartzJobBean>) Class.forName(jobInfo.getJobClass()),
						false, context, jobInfo.getJobName(), jobInfo.getJobGroup(), null);
				Trigger trigger;
				if (jobInfo.getCronJob()) {
					trigger = scheduleCreator.createCronTrigger(jobInfo);
				} else {
					trigger = scheduleCreator.createSimpleTrigger(jobInfo);
				}
				scheduler.scheduleJob(jobDetail, trigger);
				jobInfo.setJobStatus("SCHEDULED");
				jobInfo = schedulerRepository.save(jobInfo);
				jobInfo.getJobDataMap().getData().setJobId(jobInfo.getId());
				jobInfo.setInterfaceName("interface_" + jobInfo.getId());
				schedulerRepository.save(jobInfo);
			} else {
				log.error("scheduleNewJobRequest.jobAlreadyExist");
			}
		} catch (ClassNotFoundException e) {
			log.error("Class Not Found - {}", jobInfo.getJobClass(), e);
		} catch (SchedulerException e) {
			log.error(e.getMessage(), e);
		}
	}

	private void updateScheduleJob(SchedulerJobInfo jobInfo) {
		Trigger newTrigger;
		if (jobInfo.getCronJob()) {
			newTrigger = scheduleCreator.createCronTrigger(jobInfo);
		} else {
			newTrigger = scheduleCreator.createSimpleTrigger(jobInfo);
		}
		try {
			schedulerFactoryBean.getScheduler().rescheduleJob(TriggerKey.triggerKey(jobInfo.getJobName()), newTrigger);
			jobInfo.setJobStatus("SCHEDULED");
			log.info("data1: {}", jobInfo.getJobDataMap().getData());
			jobInfo = schedulerRepository.save(jobInfo);
			log.info("data: {}", jobInfo.getJobDataMap().getData().getJobData());
			jobInfo.getJobDataMap().getData().setJobId(jobInfo.getId());
			jobInfo.setInterfaceName("interface_" + jobInfo.getId());
			schedulerRepository.save(jobInfo);
		} catch (SchedulerException e) {
			log.error(e.getMessage(), e);
		}
	}

}
