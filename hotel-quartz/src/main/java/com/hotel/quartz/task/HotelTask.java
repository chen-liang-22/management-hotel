package com.hotel.quartz.task;

import org.springframework.stereotype.Component;
import com.hotel.common.utils.StringUtils;

/**
 * 定时任务调度测试
 * 
 * @author hotel
 */
@Component("hotelTask")
public class HotelTask
{
    public void hotelMultipleParams(String s, Boolean b, Long l, Double d, Integer i)
    {
        System.out.println(StringUtils.format("执行多参方法： 字符串类型{}，布尔类型{}，长整型{}，浮点型{}，整形{}", s, b, l, d, i));
    }

    public void hotelParams(String params)
    {
        System.out.println("执行有参方法：" + params);
    }

    public void hotelNoParams()
    {
        System.out.println("执行无参方法");
    }
}
