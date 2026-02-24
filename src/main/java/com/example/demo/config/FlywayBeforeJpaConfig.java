package com.example.demo.config;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.stereotype.Component;

/**
 * Tắt: Flyway đã chạy trong FlywayRunner.run() trước Spring, không cần depends-on nữa.
 * Giữ class để tham khảo; có thể xóa file nếu muốn.
 */
// @Component
public class FlywayBeforeJpaConfig implements BeanFactoryPostProcessor {

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        if (!(beanFactory instanceof BeanDefinitionRegistry registry)) {
            return;
        }
        if (!registry.containsBeanDefinition("entityManagerFactory")) {
            return;
        }
        BeanDefinition bd = registry.getBeanDefinition("entityManagerFactory");
        String[] dependsOn = bd.getDependsOn();
        if (dependsOn == null) {
            bd.setDependsOn("flywayMigrationRunner");
        } else {
            for (String d : dependsOn) {
                if ("flywayMigrationRunner".equals(d)) return;
            }
            String[] newDependsOn = new String[dependsOn.length + 1];
            System.arraycopy(dependsOn, 0, newDependsOn, 0, dependsOn.length);
            newDependsOn[dependsOn.length] = "flywayMigrationRunner";
            bd.setDependsOn(newDependsOn);
        }
    }
}
