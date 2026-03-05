package com.roger.blogspring.util;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class DateUtil {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String format(Date date){
        return DATE_FORMAT.format(date.toInstant().atZone(ZoneId.systemDefault()));
    }



}
