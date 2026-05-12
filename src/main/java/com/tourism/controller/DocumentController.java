package com.tourism.controller;

import com.tourism.entity.Participant;
import com.tourism.entity.PaymentRecord;
import com.tourism.entity.TourApplication;
import com.tourism.entity.TourGroup;
import com.tourism.service.ApplicationService;
import com.tourism.service.ParticipantService;
import com.tourism.service.PaymentService;
import com.tourism.service.TourGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.*;

@CrossOrigin
@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private TourGroupService tourGroupService;

    @Autowired
    private ParticipantService participantService;

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/confirmation/{applicationId}")
    public Map<String, Object> generateConfirmation(@PathVariable Long applicationId) {
        Map<String, Object> result = new HashMap<>();

        TourApplication application = applicationService.getApplicationById(applicationId);
        if (application == null) {
            result.put("success", false);
            result.put("message", "申请不存在");
            return result;
        }

        TourGroup tourGroup = tourGroupService.getTourGroupById(application.getGroupId());
        List<Participant> participants = participantService.getParticipantsByApplicationId(applicationId);
        List<PaymentRecord> payments = paymentService.getPaymentRecordsByApplicationId(applicationId);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        result.put("success", true);
        result.put("confirmation", generateConfirmationContent(application, tourGroup, participants, payments, sdf));

        return result;
    }

    @GetMapping("/confirmation/{applicationId}/print")
    public void printConfirmation(@PathVariable Long applicationId, HttpServletResponse response) throws IOException {
        TourApplication application = applicationService.getApplicationById(applicationId);
        TourGroup tourGroup = tourGroupService.getTourGroupById(application.getGroupId());
        List<Participant> participants = participantService.getParticipantsByApplicationId(applicationId);
        List<PaymentRecord> payments = paymentService.getPaymentRecordsByApplicationId(applicationId);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println(generateHtmlDocument("旅游确认书 - " + application.getApplicantName(), generateConfirmationContent(application, tourGroup, participants, payments, sdf)));
        out.flush();
    }

    @GetMapping("/receipt/{applicationId}")
    public Map<String, Object> generateReceipt(@PathVariable Long applicationId, @RequestParam(required = false) String paymentType) {
        Map<String, Object> result = new HashMap<>();

        TourApplication application = applicationService.getApplicationById(applicationId);
        if (application == null) {
            result.put("success", false);
            result.put("message", "申请不存在");
            return result;
        }

        TourGroup tourGroup = tourGroupService.getTourGroupById(application.getGroupId());
        List<PaymentRecord> payments = paymentService.getPaymentRecordsByApplicationId(applicationId);

        PaymentRecord targetPayment = null;
        if (paymentType != null) {
            for (PaymentRecord p : payments) {
                if (paymentType.equals(p.getPaymentType())) {
                    targetPayment = p;
                    break;
                }
            }
        } else {
            if (!payments.isEmpty()) {
                targetPayment = payments.get(0);
            }
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        result.put("success", true);
        result.put("receipt", generateReceiptContent(application, tourGroup, targetPayment, sdf));

        return result;
    }

    @GetMapping("/receipt/{applicationId}/print")
    public void printReceipt(@PathVariable Long applicationId, @RequestParam(required = false) String paymentType, HttpServletResponse response) throws IOException {
        TourApplication application = applicationService.getApplicationById(applicationId);
        TourGroup tourGroup = tourGroupService.getTourGroupById(application.getGroupId());
        List<PaymentRecord> payments = paymentService.getPaymentRecordsByApplicationId(applicationId);

        PaymentRecord targetPayment = null;
        if (paymentType != null) {
            for (PaymentRecord p : payments) {
                if (paymentType.equals(p.getPaymentType())) {
                    targetPayment = p;
                    break;
                }
            }
        } else {
            if (!payments.isEmpty()) {
                targetPayment = payments.get(0);
            }
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println(generateHtmlDocument("收据 - " + application.getApplicantName(), generateReceiptContent(application, tourGroup, targetPayment, sdf)));
        out.flush();
    }

    @GetMapping("/balance-notice/{applicationId}")
    public Map<String, Object> generateBalanceNotice(@PathVariable Long applicationId) {
        Map<String, Object> result = new HashMap<>();

        TourApplication application = applicationService.getApplicationById(applicationId);
        if (application == null) {
            result.put("success", false);
            result.put("message", "申请不存在");
            return result;
        }

        TourGroup tourGroup = tourGroupService.getTourGroupById(application.getGroupId());
        List<Participant> participants = participantService.getParticipantsByApplicationId(applicationId);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 10);
        Date deadline = cal.getTime();

        result.put("success", true);
        result.put("notice", generateBalanceNoticeContent(application, tourGroup, participants, deadline, sdf));

        return result;
    }

    @GetMapping("/balance-notice/{applicationId}/print")
    public void printBalanceNotice(@PathVariable Long applicationId, HttpServletResponse response) throws IOException {
        TourApplication application = applicationService.getApplicationById(applicationId);
        TourGroup tourGroup = tourGroupService.getTourGroupById(application.getGroupId());
        List<Participant> participants = participantService.getParticipantsByApplicationId(applicationId);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 10);
        Date deadline = cal.getTime();

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println(generateHtmlDocument("余款交款单 - " + application.getApplicantName(), generateBalanceNoticeContent(application, tourGroup, participants, deadline, sdf)));
        out.flush();
    }

    private String generateConfirmationContent(TourApplication application, TourGroup tourGroup, List<Participant> participants, List<PaymentRecord> payments, SimpleDateFormat sdf) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================<br>");
        sb.append("            旅游确认书<br>");
        sb.append("========================================<br><br>");

        sb.append("<strong>旅游团信息</strong><br>");
        sb.append("团代码：").append(tourGroup.getGroupCode()).append("<br>");
        sb.append("路线名称：").append(tourGroup.getRouteName()).append("<br>");
        sb.append("出发日期：").append(sdf.format(tourGroup.getDepartureDate())).append("<br>");
        sb.append("价格：¥").append(tourGroup.getPrice()).append("/人<br><br>");

        sb.append("<strong>申请人信息</strong><br>");
        sb.append("申请人姓名：").append(application.getApplicantName()).append("<br>");
        sb.append("联系电话：").append(application.getApplicantPhone()).append("<br>");
        sb.append("申请日期：").append(sdf.format(application.getApplyDate())).append("<br><br>");

        sb.append("<strong>参加人员信息</strong><br>");
        for (Participant p : participants) {
            sb.append("- ").append(p.getName()).append(" (").append(p.getGender()).append(", ").append(p.getParticipantType()).append(")<br>");
            sb.append("  电话：").append(p.getPhone()).append("<br>");
        }
        sb.append("<br>");

        sb.append("<strong>费用明细</strong><br>");
        sb.append("大人人数：").append(application.getAdultCount()).append("人<br>");
        sb.append("小孩人数：").append(application.getChildCount()).append("人<br>");
        sb.append("总金额：¥").append(application.getTotalAmount()).append("<br>");
        sb.append("已付订金：¥").append(application.getDepositAmount()).append("<br>");
        sb.append("余款：¥").append(application.getBalanceAmount()).append("<br><br>");

        sb.append("<strong>支付状态：").append(application.getPaymentStatus()).append("</strong><br><br>");

        sb.append("========================================<br>");
        sb.append("打印日期：").append(sdf.format(new Date())).append("<br>");
        sb.append("武汉旅行社<br>");

        return sb.toString();
    }

    private String generateReceiptContent(TourApplication application, TourGroup tourGroup, PaymentRecord payment, SimpleDateFormat sdf) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================<br>");
        sb.append("            收        据<br>");
        sb.append("========================================<br><br>");

        if (payment != null) {
            sb.append("收据编号：").append(payment.getId()).append("<br>");
            sb.append("支付类型：").append(payment.getPaymentType()).append("<br>");
            sb.append("金额：¥").append(payment.getAmount()).append("<br>");
            sb.append("支付日期：").append(sdf.format(payment.getPaymentDate())).append("<br>");
            sb.append("支付方式：").append(payment.getPaymentMethod()).append("<br>");
            if (payment.getRemark() != null && !payment.getRemark().isEmpty()) {
                sb.append("备注：").append(payment.getRemark()).append("<br>");
            }
        } else {
            sb.append("暂无支付记录<br>");
        }

        sb.append("<br>========================================<br>");
        sb.append("申请人：").append(application.getApplicantName()).append("<br>");
        sb.append("旅游团：").append(tourGroup.getRouteName()).append("<br>");
        sb.append("出发日期：").append(sdf.format(tourGroup.getDepartureDate())).append("<br><br>");

        sb.append("打印日期：").append(sdf.format(new Date())).append("<br>");
        sb.append("武汉旅行社<br>");

        return sb.toString();
    }

    private String generateBalanceNoticeContent(TourApplication application, TourGroup tourGroup, List<Participant> participants, Date deadline, SimpleDateFormat sdf) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================<br>");
        sb.append("          余款交款单<br>");
        sb.append("========================================<br><br>");

        sb.append("<strong>申请人信息</strong><br>");
        sb.append("申请人姓名：").append(application.getApplicantName()).append("<br>");
        sb.append("联系电话：").append(application.getApplicantPhone()).append("<br><br>");

        sb.append("<strong>旅游团信息</strong><br>");
        sb.append("团代码：").append(tourGroup.getGroupCode()).append("<br>");
        sb.append("路线名称：").append(tourGroup.getRouteName()).append("<br>");
        sb.append("出发日期：").append(sdf.format(tourGroup.getDepartureDate())).append("<br><br>");

        sb.append("<strong>参加人员</strong><br>");
        for (Participant p : participants) {
            sb.append("- ").append(p.getName()).append("<br>");
        }
        sb.append("<br>");

        sb.append("<strong>费用明细</strong><br>");
        sb.append("总金额：¥").append(application.getTotalAmount()).append("<br>");
        sb.append("已付订金：¥").append(application.getDepositAmount()).append("<br>");
        sb.append("<strong style='color:red;'>应缴余款：¥").append(application.getBalanceAmount()).append("</strong><br><br>");

        sb.append("<strong style='color:red;'>交款期限：").append(sdf.format(deadline)).append("</strong><br><br>");

        sb.append("========================================<br>");
        sb.append("请于上述日期前缴清余款，否则将影响正常出行。<br><br>");
        sb.append("打印日期：").append(sdf.format(new Date())).append("<br>");
        sb.append("武汉旅行社<br>");

        return sb.toString();
    }

    private String generateHtmlDocument(String title, String content) {
        return "<!DOCTYPE html><html><head><meta charset='UTF-8'>" +
                "<title>" + title + "</title>" +
                "<style>body{font-family:'SimSun',serif;padding:20px;line-height:1.8;} " +
                "h2{text-align:center;margin-bottom:20px;} " +
                "strong{color:#333;} " +
                "@media print{.no-print{display:none;}}</style>" +
                "</head><body>" +
                "<button class='no-print' onclick='window.print()'>打印</button>" +
                "<div>" + content + "</div>" +
                "</body></html>";
    }
}
