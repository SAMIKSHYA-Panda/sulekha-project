<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core" %>
<%@ taglib prefix="h" uri="http://java.sun.com/jsf/html" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <title>Recepient Profile</title>
    <link rel="stylesheet" href="/HealthSureClient/resources/css/profile.css" />
</head>

<body>

<f:view>
    <jsp:include page="/navbar/NavRecepient.jsp" />
    <div class="container">
        <h1 class="heading-primary">
            Welcome, <h:outputText value="#{sessionScope.full_name}" />
        </h1>

        <div class="details-box">
            <p><strong>Recipient ID:</strong> <h:outputText value="#{sessionScope.recipient_id}" /></p>
            <p><strong>Recipient Name:</strong> <h:outputText value="#{sessionScope.full_name}" /></p>
            <p><strong>UserName:</strong> <h:outputText value="#{sessionScope.UserName}" /></p>
            <p><strong>Email:</strong> <h:outputText value="#{sessionScope.Email}" /></p>
            <p><strong>Address:</strong> <h:outputText value="#{sessionScope.Address}" /></p>
            <p><strong>Gender:</strong> <h:outputText value="#{sessionScope.Gender}" /></p>
            <p><strong>Date Of Birth:</strong> <h:outputText value="#{sessionScope.Date_Of_Birth}" /></p>
        </div>

        <div class="button-group">
        


<h:form>

<h:form>
    <h:commandButton value="Logout" action="#{recipientEnrollmentController.logout}" styleClass="button-red"
                     onclick="clearOtpState()" />
</h:form>

<script type="text/javascript">
    function clearOtpState() {
        sessionStorage.removeItem("sendOtpDisabled");
        sessionStorage.removeItem("otpTimerEnd");
        sessionStorage.removeItem("otpEmail");
    }
</script>

</h:form>

            <h:form>
                <h:commandButton value="Reset Password" action="#{recipientEnrollmentController.resetPassword}" styleClass="button-yellow" />
            </h:form>
        </div>
    </div>
</f:view>

<jsp:include page="/footer/Footer.jsp" />
</body>
</html>
