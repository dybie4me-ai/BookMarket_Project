<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    <%@ page import="java.util.*,dao.*,vo.*"%>
<jsp:useBean id="dao" class="dao.planB_DAO"/>
<jsp:useBean id="vo" class="vo.planB_VO"/>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>
<%
    vo= dao.getDeptInfo("10");
    out.println(vo.getDeptNo());
    out.println(vo.getDname());
    out.println(vo.getLoc());
%>
</body>
</html>