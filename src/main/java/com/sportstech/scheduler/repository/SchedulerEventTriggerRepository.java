package com.sportstech.scheduler.repository;

import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.config.jpa.repository.SportstechRepository;
import com.sportstech.model.common.SchedulerEventTrigger;

@RepositoryRestResource
public interface SchedulerEventTriggerRepository extends SportstechRepository<SchedulerEventTrigger, Long> {

}
