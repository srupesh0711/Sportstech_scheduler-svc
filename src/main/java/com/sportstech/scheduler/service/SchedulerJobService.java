package com.sportstech.scheduler.service;

import com.sportstech.model.common.SchedulerJobInfo;
import com.sportstech.model.common.dto.UpdateSchedulerDTO;

public interface SchedulerJobService {

	String createScheduler(SchedulerJobInfo job);

	String updateScheduler(UpdateSchedulerDTO job);

	String deleteJob(String jobName, String jobGroup);

}
