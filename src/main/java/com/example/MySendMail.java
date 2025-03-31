package com.example;

import java.util.Properties;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import javax.mail.internet.MimeMessage;



public class MySendMail {

    public String ipAddress;

    public boolean sendMail(String title,String ipAddress)    {
        try {
            //JavaMail第三方库
            JavaMailSenderImpl mailSender = new JavaMailSenderImpl();

            //1.邮件服务器的参数设置
            mailSender.setHost("smtp.qq.com");
            mailSender.setPort(465);
            mailSender.setUsername("5407472@qq.com");
            mailSender.setPassword("olddbtfrtowhcbbg");//邮箱服务器的授权码
            mailSender.setDefaultEncoding("Utf-8");

            Properties p = new Properties();
            p.setProperty("mail.smtp.timeout", "25000");//邮件超时
            p.setProperty("mail.smtp.auth", "false");
            p.setProperty("mail.smtp.ssl.enable", "true"); //关键

            mailSender.setJavaMailProperties(p);//属性注入

            //2.邮件设定
            //JavaMailSenderImpl mailSender = createMailSender(config);
            MimeMessage mimeMessage = mailSender.createMimeMessage();

            //设置utf-8编码
            MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            messageHelper.setFrom("5407472@qq.com"); //发件人
            //收件人
            messageHelper.setTo("5407472@qq.com");
            //抄送
            //messageHelper.setCc("5407472@qq.com");

            //主题
            messageHelper.setSubject(ipAddress+" "+title);

            //邮件正文
            //String content = getFreemarkerContent(template.getContent(), params);
            //messageHelper.setText("<html><h1>测试</h1></html>",true);
            messageHelper.setText(title);

            //int status = Constant.SUCCESS;
            //发送邮件
            try {
                mailSender.send(mimeMessage);
            } catch (Exception e) {
                //status = Constant.FAIL;
                //logger.error("send error", e);
                return false;
            }
        }
        catch(Exception ex){
            //logger.error(ex.getMessage());
            return false;
        }
        return true;
    }
}
