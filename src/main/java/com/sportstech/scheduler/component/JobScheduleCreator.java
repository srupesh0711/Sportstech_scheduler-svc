package com.sportstech.scheduler.component;

import java.text.ParseException;
import java.util.Date;

import org.quartz.CronTrigger;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.SimpleTrigger;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.quartz.CronTriggerFactoryBean;
import org.springframework.scheduling.quartz.JobDetailFactoryBean;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.scheduling.quartz.SimpleTriggerFactoryBean;
import org.springframework.stereotype.Component;

import com.sportstech.model.common.SchedulerJobInfo;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JobScheduleCreator {

	public JobDetail createJob(Class<? extends QuartzJobBean> jobClass, boolean isDurable, ApplicationContext context,
			String jobName, String jobGroup, JobDataMap jobDataMap) {
		JobDetailFactoryBean factoryBean = new JobDetailFactoryBean();
		factoryBean.setJobClass(jobClass);
		factoryBean.setDurability(isDurable);
		factoryBean.setApplicationContext(context);
		factoryBean.setName(jobName);
		factoryBean.setGroup(jobGroup);
		factoryBean.setJobDataMap(jobDataMap);
		factoryBean.afterPropertiesSet();
		return factoryBean.getObject();
	}

	public CronTrigger createCronTrigger(SchedulerJobInfo jobInfo) {
		CronTriggerFactoryBean factoryBean = new CronTriggerFactoryBean();
		factoryBean.setName(jobInfo.getJobName());
		factoryBean.setCronExpression(jobInfo.getCronExpression());
		factoryBean.setStartTime(Date.from(jobInfo.getStartTime()));
		factoryBean.setMisfireInstruction(SimpleTrigger.MISFIRE_INSTRUCTION_FIRE_NOW);
		// TODO: Add End Time
		try {
			factoryBean.afterPropertiesSet();
		} catch (ParseException e) {
			log.error(e.getMessage(), e);
		}
		return factoryBean.getObject();
	}

	public SimpleTrigger createSimpleTrigger(SchedulerJobInfo jobInfo) {
		SimpleTriggerFactoryBean factoryBean = new SimpleTriggerFactoryBean();
		factoryBean.setName(jobInfo.getJobName());
		factoryBean.setStartTime(Date.from(jobInfo.getStartTime()));
		factoryBean.setRepeatInterval(jobInfo.getRepeatTime());
		factoryBean.setRepeatCount(jobInfo.getRepeatCount());
		factoryBean.setMisfireInstruction(SimpleTrigger.MISFIRE_INSTRUCTION_FIRE_NOW);
		factoryBean.afterPropertiesSet();
		return factoryBean.getObject();
	}

}
