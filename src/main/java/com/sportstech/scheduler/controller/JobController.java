package com.sportstech.scheduler.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.sportstech.config.language.SystemMessageHandler;
import com.sportstech.config.language.util.SystemMessageCodeConstants;
import com.sportstech.config.language.util.SystemMessageScopeConstants;
import com.sportstech.config.response.Response;
import com.sportstech.config.response.StandardResponseData;
import com.sportstech.model.common.SchedulerJobInfo;
import com.sportstech.model.common.dto.UpdateSchedulerDTO;
import com.sportstech.scheduler.service.SchedulerJobService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
public class JobController {

	@Autowired
	private SystemMessageHandler systemMessageHandler;

	@Autowired
	private SchedulerJobService scheduleJobService;

	@PostMapping(value = { "/scheduler", "/scheduler/" })
	public ResponseEntity<StandardResponseData<String>> createScheduler(@RequestBody @Valid SchedulerJobInfo job) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, scheduleJobService.createScheduler(job));
	}

	@PostMapping(value = { "/reschedule", "/reschedule/" })
	public ResponseEntity<StandardResponseData<String>> updateScheduler(@RequestBody @Valid UpdateSchedulerDTO job) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, scheduleJobService.updateScheduler(job));
	}

	@DeleteMapping("/scheduler/{jobName}/{jobGroup}")
	public ResponseEntity<StandardResponseData<String>> deleteJob(@PathVariable("jobName") String jobName,
			@PathVariable("jobGroup") String jobGroup) {
		return Response
				.standard(
						systemMessageHandler
								.getSystemMessage(SystemMessageCodeConstants.SUCCESS, SystemMessageScopeConstants.GLOBAL).getBody(),
						HttpStatus.OK, scheduleJobService.deleteJob(jobName, jobGroup));

	}

}
