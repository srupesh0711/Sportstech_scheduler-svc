package com.sportstech.scheduler.job;

import java.util.Objects;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;

import com.fasterxml.jackson.databind.ObjectMapper;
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

	@Override
	protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
		SchedulerJobInfo jobInfo = schedulerRepository.findByJobName(context.getJobDetail().getKey().getName());
		try {
			JobDataMap jobDataMap = context.getMergedJobDataMap();
			String mapData = mapper.writeValueAsString(jobDataMap);
			log.info(mapData);
			// kafkaUtil.sendMessage(jobDataMap.get("source_topic").toString(), mapData);
		} catch (Exception e) {
			log.error("CronJob :: Exception in executeInternal ", e);
		} finally {
			SchedulerEventTrigger eventTrigger = new SchedulerEventTrigger();
			eventTrigger.setSchedulerJobInfo(jobInfo);
			eventTrigger.setStatus("TRIGGERED");
			schedulerEventTriggerRepository.save(eventTrigger);
			if (Objects.isNull(context.getNextFireTime())) {
				jobInfo.setJobStatus("EXECUTED");
				schedulerRepository.save(jobInfo);
			}
		}

	}

}
