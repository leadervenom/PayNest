package com.paynest.paynest.common.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.paynest.paynest.common.filter.AuthFilter;

/**
 * Web setup shared by all modules. Owner: Member A (Sai).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

	/** Runs AuthFilter on every request before any controller. */
	@Bean
	public FilterRegistrationBean<AuthFilter> authFilter() {
		FilterRegistrationBean<AuthFilter> reg = new FilterRegistrationBean<>(new AuthFilter());
		reg.addUrlPatterns("/*");
		reg.setOrder(1);
		return reg;
	}
}
