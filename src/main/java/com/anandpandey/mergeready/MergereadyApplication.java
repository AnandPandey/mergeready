package com.anandpandey.mergeready;

import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MergereadyApplication {

	public static void main(String[] args) {
		SpringApplication.run(MergereadyApplication.class, args);
	}

	/** Builds the rules from application.properties, so another program can use its own labels. */
	@Bean
	ReadinessRules readinessRules(
			@Value("${mergeready.required-label}") String requiredLabel,
			@Value("${mergeready.level-labels}") Set<String> levelLabels) {
		return new ReadinessRules(requiredLabel, levelLabels);
	}

}
