<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mes réclamations</title>
</head>
<body>
    <h1>Mes réclamations</h1>

    <c:if test="${not empty erreur}">
        <p id="erreur" role="alert"><c:out value="${erreur}"/></p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/mes-reclamations">
        <input type="hidden" name="etudiant" value="<c:out value="${etudiant}"/>">

        <div>
            <label for="noteId">Note</label>
            <select id="noteId" name="noteId" required>
                <c:forEach var="note" items="${notes}">
                    <option value="<c:out value="${note.id}"/>">
                        <c:out value="${note.id}"/> -
                        <c:out value="${note.valeur}"/> -
                        <c:out value="${note.commentaire}"/>
                    </option>
                </c:forEach>
            </select>
        </div>

        <div>
            <label for="motif">Motif (10 à 500 caractères)</label>
            <textarea id="motif" name="motif" minlength="10" maxlength="500"
                      required><c:out value="${motif}"/></textarea>
        </div>

        <button type="submit">Déposer la réclamation</button>
    </form>

    <table border="1">
        <thead>
            <tr>
                <th>Note</th>
                <th>Motif</th>
                <th>Statut</th>
                <th>Réponse</th>
                <th>Date</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="reclamation" items="${reclamations}">
                <tr>
                    <td><c:out value="${reclamation.noteId}"/></td>
                    <td><c:out value="${reclamation.motif}"/></td>
                    <td><c:out value="${reclamation.statut}"/></td>
                    <td><c:out value="${reclamation.reponse}"/></td>
                    <td><c:out value="${reclamation.deposeeLe}"/></td>
                </tr>
            </c:forEach>
        </tbody>
    </table>
</body>
</html>
