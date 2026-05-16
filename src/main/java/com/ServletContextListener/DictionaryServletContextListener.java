package com.ServletContextListener;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.DictionaryEntity;
import com.service.DictionaryService;
import com.thread.MyThreadMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 字典初始化监视器
 */
@WebListener
public class DictionaryServletContextListener implements ServletContextListener {

    private static final Logger logger = LoggerFactory.getLogger(DictionaryServletContextListener.class);
    private MyThreadMethod myThreadMethod;

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("----------服务器停止----------");
    }

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            // ===================== 修复点1：获取 Spring 上下文（增加空值判断）=====================
            ApplicationContext appContext = WebApplicationContextUtils.getWebApplicationContext(sce.getServletContext());
            if (appContext == null) {
                logger.error("Spring 上下文未初始化，跳过字典加载！");
                return;
            }

            // ===================== 修复点2：安全获取 Bean =====================
            DictionaryService dictionaryService = (DictionaryService) appContext.getBean("dictionaryService");

            logger.info("----------字典表初始化开始----------");
            List<DictionaryEntity> dictionaryEntities = dictionaryService.selectList(new EntityWrapper<>());
            Map<String, Map<Integer, String>> map = new HashMap<>();
            for (DictionaryEntity d : dictionaryEntities) {
                Map<Integer, String> m = map.get(d.getDicCode());
                if (m == null || m.isEmpty()) {
                    m = new HashMap<>();
                }
                m.put(d.getCodeIndex(), d.getIndexName());
                map.put(d.getDicCode(), m);
            }
            sce.getServletContext().setAttribute("dictionaryMap", map);
            logger.info("----------字典表初始化完成----------");

        } catch (Exception e) {
            logger.error("字典初始化失败，不影响项目启动：", e);
        }

        // ===================== 修复点3：线程安全启动 =====================
        try {
            logger.info("----------线程执行开始----------");
            if (myThreadMethod == null) {
                myThreadMethod = new MyThreadMethod();
                myThreadMethod.start();
            }
            logger.info("----------线程执行结束----------");
        } catch (Exception e) {
            logger.error("线程启动失败：", e);
        }
    }
}