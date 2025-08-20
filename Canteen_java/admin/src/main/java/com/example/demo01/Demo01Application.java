package com.example.demo01;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan("com.example.demo01.mapper")
@ComponentScan({"com.example.demo01", "com.sms", "com.minio"})
public class Demo01Application {

	public static void main(String[] args) {
		SpringApplication.run(Demo01Application.class, args);


		System.out.println("=================================");
		System.out.println("管理员端启动成功！");
		System.out.println("端口: 8081");
		System.out.println("接口文档: http://localhost:8081/admin/doc.html");
		System.out.println("=================================");
	}



}
