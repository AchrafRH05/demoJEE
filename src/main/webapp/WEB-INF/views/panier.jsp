<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr"><head><meta charset="UTF-8"><title>Mon panier - TP5</title>
<style>
body{font-family:Arial,sans-serif;background:#f3f4f6;padding:30px;color:#172033}
.container{max-width:1000px;margin:auto;background:white;padding:26px;border-radius:12px}
.btn{display:inline-block;padding:9px 13px;color:white;text-decoration:none;border:0;border-radius:5px;cursor:pointer}
.blue{background:#2563eb}.green{background:#16a34a}.red{background:#dc2626}
table{width:100%;border-collapse:collapse;margin:22px 0}th,td{padding:12px;border:1px solid #ddd;text-align:left}
th{background:#1e4f91;color:white}.flash{background:#ecfdf5;color:#166534;padding:12px;border-radius:6px}
.total{text-align:right;font-size:1.2rem;font-weight:bold}
</style></head><body><main class="container">
<h1>Mon panier</h1>
<p><a class="btn blue" href="${pageContext.request.contextPath}/produits">← Continuer les achats</a></p>
<c:if test="${not empty sessionScope.message}">
<p class="flash"><c:out value="${sessionScope.message}"/></p><c:remove var="message" scope="session"/>
</c:if>
<c:choose><c:when test="${empty lignes}">
<p>Votre panier est vide.</p>
</c:when><c:otherwise>
<table><thead><tr><th>Produit</th><th>Prix unitaire</th><th>Quantité</th><th>Sous-total</th><th>Action</th></tr></thead>
<tbody><c:forEach var="ligne" items="${lignes}">
<tr>
<td><c:out value="${ligne.produit.nom}"/></td>
<td><fmt:formatNumber value="${ligne.produit.prix}" minFractionDigits="2"/> DH</td>
<td><c:out value="${ligne.quantite}"/></td>
<td><fmt:formatNumber value="${ligne.sousTotal}" minFractionDigits="2"/> DH</td>
<td><form method="post" action="${pageContext.request.contextPath}/panier">
<input type="hidden" name="action" value="retirer"><input type="hidden" name="produitId" value="${ligne.produit.id}">
<button class="btn red" type="submit">Retirer</button></form></td>
</tr></c:forEach></tbody></table>
<p class="total">Total : <fmt:formatNumber value="${total}" minFractionDigits="2"/> DH</p>
<form method="post" action="${pageContext.request.contextPath}/panier" style="text-align:right">
<input type="hidden" name="action" value="commander">
<button class="btn green" type="submit">Commander</button></form>
</c:otherwise></c:choose>
</main></body></html>
