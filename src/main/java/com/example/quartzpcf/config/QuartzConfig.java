package com.example.quartzpcf.config;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;


import javax.sql.DataSource;
import java.util.Properties;


@Configuration
public class QuartzConfig {


@Bean
public JobDetail clusteredJobDetail() {
return JobBuilder.newJob(SampleClusteredJob.class)
.withIdentity("sampleClusteredJob")
.storeDurably(true) // Keep job even if no triggers
.build();
}


@Bean
public Trigger fifteenMinuteTrigger(
@Value("${app.schedule.cron:0 0/15 * * * ?}") String cron,
JobDetail clusteredJobDetail) {
return TriggerBuilder.newTrigger()
.forJob(clusteredJobDetail)
.withIdentity("sampleClusteredJob.trigger")
.withSchedule(CronScheduleBuilder.cronSchedule(cron)
// If a trigger is missed while node was down or job was running, skip catch-up
.withMisfireHandlingInstructionDoNothing())
.build();
}


@Bean
public SchedulerFactoryBean schedulerFactoryBean(
DataSource dataSource,
AutowireCapableBeanFactory beanFactory,
@Value("${spring.application.name:quartz-pcf}") String appName,
@Value("${app.quartz.threadCount:5}") int threadCount,
@Value("${app.quartz.clusterCheckinMs:10000}") long clusterCheckinMs,
JobDetail clusteredJobDetail,
Trigger fifteenMinuteTrigger) {


Properties props = new Properties();
// Scheduler identity
props.setProperty("org.quartz.scheduler.instanceName", appName + "-scheduler");
props.setProperty("org.quartz.scheduler.instanceId", "AUTO");


// ThreadPool
props.setProperty("org.quartz.threadPool.class", "org.quartz.simpl.SimpleThreadPool");
props.setProperty("org.quartz.threadPool.threadCount", String.valueOf(threadCount));
props.setProperty("org.quartz.threadPool.threadPriority", "5");


// JobStore: JDBC clustered store with row-level locks
props.setProperty("org.quartz.jobStore.class", "org.quartz.impl.jdbcjobstore.JobStoreTX");
props.setProperty("org.quartz.jobStore.driverDelegateClass", "org.quartz.impl.jdbcjobstore.PostgreSQLDelegate");
props.setProperty("org.quartz.jobStore.tablePrefix", "QRTZ_");
props.setProperty("org.quartz.jobStore.isClustered", "true");
props.setProperty("org.quartz.jobStore.clusterCheckinInterval", String.valueOf(clusterCheckinMs));
props.setProperty("org.quartz.jobStore.misfireThreshold", "60000");


// Use DB-based locks (default). For high-contention, consider SelectWithLock on delegate.


SchedulerFactoryBean factory = new SchedulerFactoryBean();
factory.setDataSource(dataSource);
factory.setQuartzProperties(props);
factory.setJobFactory(new AutowiringSpringBeanJobFactory(beanFactory));
factory.setSchedulerName(appName + "-scheduler");
factory.setAutoStartup(true);
factory.setStartupDelay(10); // allow DB to be ready
factory.setOverwriteExistingJobs(true);
factory.setWaitForJobsToCompleteOnShutdown(true);


factory.setJobDetails(clusteredJobDetail);
factory.setTriggers(fifteenMinuteTrigger);
return factory;
}
}