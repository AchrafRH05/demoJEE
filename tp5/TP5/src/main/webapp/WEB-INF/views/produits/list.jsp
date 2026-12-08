<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8"><title>Gestion des produits - TP4</title>
<style>
body{font-family:Arial,sans-serif;background:#f3f4f6;padding:30px;color:#172033}
.container{max-width:1150px;margin:auto;background:white;padding:25px;border-radius:10px}
.btn{display:inline-block;padding:8px 12px;color:white;text-decoration:none;border:0;border-radius:5px;cursor:pointer}
.add{background:#16a34a}.edit{background:#2563eb}.delete{background:#dc2626}.sell{background:#0891b2}
table{width:100%;border-collapse:collapse;margin-top:20px}th,td{padding:10px;border:1px solid #ddd;text-align:left}
th{background:#1e4f91;color:white}.flash{background:#ecfdf5;color:#166534;padding:12px;border-radius:6px}
.search{display:flex;gap:10px;align-items:center;flex-wrap:wrap;margin:18px 0}
input,select{padding:8px;border:1px solid #bbb;border-radius:4px}.out{color:#dc2626;font-weight:bold}
.inline{display:inline-flex;gap:5px;align-items:center}
</style>
</head>
<body><div class="container">
<h1>Gestion des produits</h1>
<p><a class="btn add" href="${pageContext.request.contextPath}/produits?action=new">+ Ajouter</a>
<a class="btn edit" href="${pageContext.request.contextPath}/dashboard">Dashboard</a> <a class="btn sell" href="${pageContext.request.contextPath}/panier">Mon panier</a></p>
<c:if test="${not empty sessionScope.message}">
 <p class="flash"><c:out value="${sessionScope.message}"/></p>
 <c:remove var="message" scope="session"/>
</c:if>
<form class="search" method="get" action="${pageContext.request.contextPath}/produits">
 <input type="text" name="q" placeholder="Rechercher par nom..." value="<c:out value='${requestScope.q}'/>">
 <label for="tri">Trier par :</label>
 <select name="tri" id="tri">
  <option value="nom" ${requestScope.tri == 'nom' ? 'selected' : ''}>Nom</option>
  <option value="prix" ${requestScope.tri == 'prix' ? 'selected' : ''}>Prix croissant</option>
  <option value="prix_desc" ${requestScope.tri == 'prix_desc' ? 'selected' : ''}>Prix décroissant</option>
  <option value="stock" ${requestScope.tri == 'stock' ? 'selected' : ''}>Stock</option>
 </select>
 <button class="btn edit" type="submit">Rechercher</button>
 <a href="${pageContext.request.contextPath}/produits">Réinitialiser</a>
</form>
<table><thead><tr><th>ID</th><th>Nom</th><th>Description</th><th>Prix</th><th>Stock</th><th>Actions</th><th>Vendre</th><th>Panier</th></tr></thead>
<tbody>
<c:forEach var="produit" items="${requestScope.produits}">
<tr>
<td><c:out value="${produit.id}"/></td><td><c:out value="${produit.nom}"/></td>
<td><c:out value="${produit.description}"/></td>
<td><fmt:formatNumber value="${produit.prix}" minFractionDigits="2" maxFractionDigits="2"/> DH</td>
<td><c:choose><c:when test="${produit.stock == 0}"><span class="out">Rupture</span></c:when><c:otherwise><c:out value="${produit.stock}"/></c:otherwise></c:choose></td>
<td>
<a class="btn edit" href="${pageContext.request.contextPath}/produits?action=edit&id=${produit.id}">Modifier</a>
<form class="inline" method="post" action="${pageContext.request.contextPath}/produits" onsubmit="return confirm('Supprimer ce produit ?');">
<input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="${produit.id}">
<button class="btn delete" type="submit">Supprimer</button></form>
</td>
<td>
<form class="inline" method="post" action="${pageContext.request.contextPath}/ventes">
<input type="hidden" name="produitId" value="${produit.id}">
<input type="number" name="quantite" min="1" value="1" required style="width:65px">
<button class="btn sell" type="submit" ${produit.stock == 0 ? 'disabled' : ''}>Vendre</button>
</form>
</td>
<td>
<form class="inline" method="post" action="${pageContext.request.contextPath}/panier">
<input type="hidden" name="action" value="ajouter">
<input type="hidden" name="produitId" value="${produit.id}">
<input type="number" name="quantite" min="1" value="1" required style="width:65px">
<button class="btn sell" type="submit" ${produit.stock == 0 ? 'disabled' : ''}>Au panier</button>
</form>
</td>
</tr>
</c:forEach>
</tbody></table>
<c:if test="${empty requestScope.produits}"><p>Aucun produit trouvé.</p></c:if>
</div></body></html>
