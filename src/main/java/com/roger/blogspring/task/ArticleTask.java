package com.roger.blogspring.task;

import com.roger.blogspring.service.ArticleService;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;


@Component
public class ArticleTask {
    @Autowired
    private ArticleService articleService;
//    private static final Logger LOGGER = (Logger) LoggerFactory.getLogger(ArticleTask.class);

//    /**
//     * 每5分钟同步浏览计数到数据库
//     */
//    @Scheduled(cron = "0 */5 * * * ?")  // 每 5 分钟
//    public void syncViewCountToDB() {
//        System.out.println("开始同步浏览计数到数据库");
//        articleService.syncViewCount();
//    }
//    /**
//     * 每5分钟同步浏览计数到数据库
//     */
//    @Scheduled(cron = "0 */5 * * * ?")  // 每 5 分钟
//    public void syncLikeCountToDB() {
//        System.out.println("开始同步点赞计数到数据库");
//        articleService.syncLikeCount();
//    }
    @Scheduled(cron = "0 */5 * * * ?")  // 每 5 分钟
    public void syncDynamicDataToDB() {
        System.out.println("开始同步动态数据到数据库");
        articleService.syncDynamicDataToDB();
    }
}
