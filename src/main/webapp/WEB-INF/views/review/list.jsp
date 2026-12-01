<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>최근 리뷰</title>
</head>
<body>
<main>
    <h1>최근 리뷰</h1>
    <c:choose>
        <c:when test="${empty reviews}">
            <p>등록된 리뷰가 없습니다.</p>
        </c:when>
        <c:otherwise>
            <table>
                <thead>
                <tr>
                    <th scope="col">번호</th>
                    <th scope="col">제목</th>
                    <th scope="col">등록 시각</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="review" items="${reviews}">
                    <tr>
                        <td><c:out value="${review.id()}"/></td>
                        <td><c:out value="${review.title()}"/></td>
                        <td><c:out value="${review.createdAt()}"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
