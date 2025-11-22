package com.example.demo.proxy;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class FeignClientInterceptor implements RequestInterceptor {

	@Override
	public void apply(RequestTemplate template) {
		// TODO Auto-generated method stub
		ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes)RequestContextHolder.getRequestAttributes();
		
		if(servletRequestAttributes != null)
		{
			HttpServletRequest request = servletRequestAttributes.getRequest();
			String authHeader = request.getHeader("Authorization");
			if(authHeader != null)
				template.header("Authorization", authHeader);
		}
	}

}
