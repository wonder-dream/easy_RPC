package com.vague.rpc.demo;

public class HelloServiceImpl implements  HelloService{

    @Override
    public String hello(String name) {
        return "Hello "+name+ "!";
    }
}
