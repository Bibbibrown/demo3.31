//package com.example.QuickStartConsumer;
//
//import org.springframework.mail.javamail.JavaMailSenderImpl;
//import org.springframework.mail.javamail.MimeMessageHelper;
//
//import javax.mail.internet.MimeMessage;
//import java.util.Properties;
//
//public class LongRunningTask implements Runnable{
//    private String message;
//    public LongRunningTask(String message) {
//        this.message = message;
//    }
//
//    @Override
//    public void run() {
//        //System.out.println("传递的参数是：" + message);
//        // 在这里可以使用message变量进行相关操作
//
//        try {
//            JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
//            mailSender.setHost("smtp.qq.com");
//            mailSender.setPort(465);
//            mailSender.setUsername("280283130@qq.com");
//            mailSender.setPassword("ypylvdovubanbgja");
//            mailSender.setDefaultEncoding("Utf-8");
//            Properties p = new Properties();
//            p.setProperty("mail.smtp.timeout", "25000");
//            p.setProperty("mail.smtp.auth", "false");
//            p.setProperty("mail.smtp.ssl.enable", "true"); //关键
//            mailSender.setJavaMailProperties(p);
//
//
//            //JavaMailSenderImpl mailSender = createMailSender(config);
//            MimeMessage mimeMessage = mailSender.createMimeMessage();
//
//            //设置utf-8编码
//            MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
//            messageHelper.setFrom("280283130@qq.com");
//
//            //收件人
//            messageHelper.setTo("280283130@qq.com");
//            //抄送
//            //messageHelper.setCc(cc);
//
//            //主题
//            messageHelper.setSubject("自动化数据系统提醒");
//
//            //邮件正文
//            //String content = getFreemarkerContent(template.getContent(), params);
//            messageHelper.setText(message, false);
//
//            //int status = Constant.SUCCESS;
//            //发送邮件
//            try {
//                mailSender.send(mimeMessage);
//            } catch (Exception e) {
//                //status = Constant.FAIL;
//                //logger.error("send error", e);
//                //return false;
//            }
//        }catch (Exception ex){
//
//        }
//    }
//
//}
