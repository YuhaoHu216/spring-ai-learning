package com.hyh.service;

import org.springframework.stereotype.Service;

@Service
public class TicketService {
    public void cancel(String ticketId,String name){
        System.out.println("取消了订单："+ticketId+"，用户："+name);
    }
}
