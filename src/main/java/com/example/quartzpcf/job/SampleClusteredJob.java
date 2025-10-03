package com.example.quartzpcf.job;


import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


@DisallowConcurrentExecution // prevents overlap of same JobDetail on a single node
@Component
public class SampleClusteredJob implements Job {
private static final Logger log = LoggerFactory.getLogger(SampleClusteredJob.class);


@Override
public void execute(JobExecutionContext context) throws JobExecutionException {
String fireInstanceId = context.getFireInstanceId();
String schedulerInstanceId = context.getScheduler().getSchedulerInstanceId();
log.info("[START] SampleClusteredJob fireInstanceId={} schedulerInstanceId={}", fireInstanceId, schedulerInstanceId);


long start = System.currentTimeMillis();
try {
// TODO: Place your real work here. Ensure it completes in ≤ 15 minutes.
// Simulate work
Thread.sleep(10_000L);
} catch (InterruptedException ie) {
Thread.currentThread().interrupt();
throw new JobExecutionException("Job interrupted", ie);
} catch (Exception e) {
log.error("Job failed", e);
throw new JobExecutionException(e);
} finally {
long tookMs = System.currentTimeMillis() - start;
log.info("[END] SampleClusteredJob completed in {} ms", tookMs);
}
}
}