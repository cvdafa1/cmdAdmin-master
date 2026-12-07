package com.cmdadmin.common.config;

import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.AdaptableJobFactory;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;

/**
 * Quartz配置类
 * 配置定时任务调度器，支持Spring依赖注入
 *
 * 【重要说明】
 * 1. 使用RAMJobStore存储任务（内存存储），重启后任务会丢失，需要从数据库重新加载
 * 2. 配置SpringBeanJobFactory支持Spring依赖注入，使Job类可以使用@Autowired注入服务
 * 3. 任务调度器在系统启动时初始化，通过JobInitializer从数据库加载任务
 *
 * 【使用方式】
 * 1. 创建Job类继承QuartzJobBase，使用@Component注解
 * 2. 在sys_job表中配置任务信息（jobName, jobGroup, cronExpression, invokeTarget等）
 * 3. 系统启动时自动加载状态为0（正常）的任务
 * 4. 可通过前端页面动态修改Cron表达式，无需重启即可生效
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Configuration
public class QuartzConfig {

    /**
     * 调度器工厂Bean
     * 用于创建和管理定时任务调度器
     *
     * 【配置说明】
     * - 设置自定义的SpringBeanJobFactory，支持Spring依赖注入
     * - 使用RAMJobStore（内存存储），任务在重启后会丢失
     * - 任务通过JobInitializer在系统启动时从数据库重新加载
     *
     * @param beanFactory Spring的Bean工厂，用于依赖注入
     * @return SchedulerFactoryBean 调度器工厂
     */
    @Bean
    public SchedulerFactoryBean schedulerFactoryBean(AutowireCapableBeanFactory beanFactory) {
        SchedulerFactoryBean factory = new SchedulerFactoryBean();
        // 设置支持Spring依赖注入的JobFactory
        factory.setJobFactory(new SpringBeanJobFactory(beanFactory));
        return factory;
    }

    /**
     * 支持Spring依赖注入的JobFactory
     *
     * 【功能说明】
     * Quartz默认使用AdaptableJobFactory创建Job实例，直接通过反射newInstance()
     * 这导致Job类无法使用Spring的依赖注入（如@Autowired）
     *
     * 【解决方案】
     * 重写createJobInstance方法，在创建Job实例后，使用Spring的BeanFactory进行自动装配
     * 使Job类可以正常使用@Autowired注入所需的服务
     *
     * 【使用示例】
     * @Component
     * public class MyJob extends QuartzJobBase {
     *     @Autowired
     *     private MyService myService; // 可以正常注入
     *
     *     @Override
     *     protected String doExecute(JobExecutionContext context) throws Exception {
     *         myService.doSomething();
     *         return "执行成功";
     *     }
     * }
     */
    public static class SpringBeanJobFactory extends AdaptableJobFactory {
        private final AutowireCapableBeanFactory beanFactory;

        public SpringBeanJobFactory(AutowireCapableBeanFactory beanFactory) {
            this.beanFactory = beanFactory;
        }

        /**
         * 创建Job实例并进行Spring依赖注入
         *
         * @param bundle 触发器触发时的任务信息包
         * @return 经过Spring依赖注入的Job实例
         * @throws Exception 创建或注入失败时抛出异常
         */
        @Override
        protected Object createJobInstance(org.quartz.spi.TriggerFiredBundle bundle) throws Exception {
            // 先通过父类创建Job实例（反射newInstance）
            Object jobInstance = super.createJobInstance(bundle);
            // 使用Spring的BeanFactory进行自动装配（依赖注入）
            beanFactory.autowireBean(jobInstance);
            return jobInstance;
        }
    }

}
