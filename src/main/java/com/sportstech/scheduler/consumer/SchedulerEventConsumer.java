package com.sportstech.scheduler.consumer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.jayway.jsonpath.JsonPath;
import com.sportstech.config.kafka.AbstractKafkaConsumer;
import com.sportstech.config.model.Event;
import com.sportstech.config.model.SchedulerTriggerEventConsumerData;
import com.sportstech.model.common.SchedulerEventTrigger;
import com.sportstech.scheduler.repository.SchedulerEventTriggerRepository;

@Component
@KafkaListener(id = "#{'${kafka.consumer.group.scheduler.job.execution.listener}'}", topics = "#{'${kafka.topic.scheduler.job.execution.listener}'}")
public class SchedulerEventConsumer extends AbstractKafkaConsumer<SchedulerTriggerEventConsumerData> {

	@Autowired
	private SchedulerEventTriggerRepository schedulerEventTriggerRepository;

	@Override
	public void handle(Event<SchedulerTriggerEventConsumerData> event) {
		SchedulerEventTrigger trigger = schedulerEventTriggerRepository.findById(event.getData().getTriggerId())
				.orElseThrow(() -> {
					throw new ResourceNotFoundException(
							String.format("SchedulerTrigger %s does not exist.", event.getData().getTriggerId()));
				});
		trigger.setStatus("COMPLETED");
		schedulerEventTriggerRepository.save(trigger);

	}

	@Override
	public SchedulerTriggerEventConsumerData convertData(String message) {
		return objectMapper.convertValue(JsonPath.read(message, "$.data"), SchedulerTriggerEventConsumerData.class);
	}

}
