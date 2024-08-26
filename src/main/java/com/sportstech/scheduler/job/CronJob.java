package com.sportstech.scheduler.job;

import java.util.Objects;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.scheduling.quartz.QuartzJobBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportstech.config.logging.LogUtil;
import com.sportstech.config.util.KafkaUtil;
import com.sportstech.model.common.SchedulerEventTrigger;
import com.sportstech.model.common.SchedulerJobInfo;
import com.sportstech.scheduler.repository.SchedulerEventTriggerRepository;
import com.sportstech.scheduler.repository.SchedulerRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@DisallowConcurrentExecution
public class CronJob extends QuartzJobBean {

	@Autowired
	private KafkaUtil kafkaUtil;

	@Autowired
	private ObjectMapper mapper;

	@Autowired
	private SchedulerEventTriggerRepository schedulerEventTriggerRepository;

	@Autowired
	private SchedulerRepository schedulerRepository;

	@Autowired
	private LogUtil log;

	@Override
	protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
		SchedulerJobInfo jobInfo = schedulerRepository
				.findByJobNameAndJobGroup(context.getJobDetail().getKey().getName(), context.getJobDetail().getKey().getGroup())
				.orElseThrow(() -> {
					throw new ResourceNotFoundException("Job not found");
				});
		try {
			log.info("Scheduler cronjob jobinfo  data map: {}", jobInfo.getJobDataMap());
			SchedulerEventTrigger eventTrigger = new SchedulerEventTrigger();
			eventTrigger.setSchedulerJobInfo(jobInfo);
			eventTrigger.setStatus("TRIGGERED");
			eventTrigger = schedulerEventTriggerRepository.save(eventTrigger);
			jobInfo.getJobDataMap().getData().setTriggerId(eventTrigger.getId());
			kafkaUtil.sendMessage(jobInfo.getTriggerTopic(), jobInfo.getJobDataMap());
		} catch (Exception e) {
			log.error("CronJob :: Exception in executeInternal ", e);
		} finally {
			if (Objects.isNull(context.getNextFireTime())) {
				jobInfo.setJobStatus("EXECUTED");
				schedulerRepository.save(jobInfo);
			}
		}

	}

}
