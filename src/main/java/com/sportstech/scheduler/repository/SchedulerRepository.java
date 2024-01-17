package com.sportstech.scheduler.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.sportstech.model.common.SchedulerJobInfo;

@RepositoryRestResource
public interface SchedulerRepository extends JpaRepository<SchedulerJobInfo, Long> {

	@Query(value = "SELECT * FROM scheduler_job_info WHERE job_name = :jobName AND job_status = 'SCHEDULED'", nativeQuery = true)
	SchedulerJobInfo findByJobName(String jobName);

	@Query(value = "SELECT * FROM scheduler_job_info WHERE job_name = :jobName AND job_group = :jobGroup AND job_status = 'SCHEDULED'", nativeQuery = true)
	Optional<SchedulerJobInfo> findByJobNameAndJobGroup(String jobName, String jobGroup);

}
