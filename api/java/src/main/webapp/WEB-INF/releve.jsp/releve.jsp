<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Relevé de l'étudiant</title>
</head>
<body>
    <h1>Relevé de l'étudiant</h1>

    <!-- عرض أخطاء التحقق إن وجدت -->
    <c:if test="${not empty erreur}">
        <p style="color: red;">${erreur}</p>
    </c:if>

    <table border="1">
        <tr>
            <th>Matière</th>
            <th>Note</th>
            <th>Commentaire</th>
        </tr>
        <c:forEach var="n" items="${notes}">
            <tr>
                <td>${n.matiereId}</td>
                <td>${n.valeur}/20</td>
                <td><c:out value="${n.commentaire}"/></td>
            </tr>
        </c:forEach>
    </table>

    <!-- نموذج إضافة نقطة جديدة -->
    <form method="post" action="releve">
        <input type="hidden" name="etudiant" value="${param.etudiant}">
        <div>
            <label>Matière ID (1-5): <input type="number" name="matiereId"></label>
        </div>
        <div>
            <label>Valeur (0-20): <input type="text" name="valeur"></label>
        </div>
        <div>
            <label>Commentaire: <input type="text" name="commentaire"></label>
        </div>
        <button type="submit">Ajouter la note</button>
    </form>
</body>
</html>
