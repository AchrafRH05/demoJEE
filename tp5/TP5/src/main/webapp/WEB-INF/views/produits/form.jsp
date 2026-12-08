<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="fr"><head><meta charset="UTF-8"><title>Produit</title>
<style>body{font-family:Arial;background:#f3f4f6;padding:30px}.box{max-width:520px;margin:auto;background:white;padding:28px;border-radius:10px}
input,textarea{width:100%;padding:10px;margin:7px 0 15px;box-sizing:border-box}button,a{padding:10px 15px;border:0;border-radius:5px;color:white;text-decoration:none;background:#16a34a}
a{background:#2563eb}.error{color:#dc2626}</style></head><body><div class="box">
<h2>${produit.id == null ? 'Ajouter un produit' : 'Modifier le produit'}</h2>
<c:if test="${not empty erreurs.global}"><p class="error"><c:out value="${erreurs.global}"/></p></c:if>
<form action="${pageContext.request.contextPath}/produits" method="post">
<c:if test="${produit.id != null}"><input type="hidden" name="id" value="${produit.id}"></c:if>
<label>Nom</label><input name="nom" minlength="2" maxlength="50" required value="<c:out value='${produit.nom}'/>">
<c:if test="${not empty erreurs.nom}"><p class="error"><c:out value="${erreurs.nom}"/></p></c:if>
<label>Description</label><textarea name="description" maxlength="255"><c:out value="${produit.description}"/></textarea>
<c:if test="${not empty erreurs.description}"><p class="error"><c:out value="${erreurs.description}"/></p></c:if>
<label>Prix</label><input type="number" name="prix" min="0.01" step="0.01" required value="${produit.prix}">
<c:if test="${not empty erreurs.prix}"><p class="error"><c:out value="${erreurs.prix}"/></p></c:if>
<label>Stock</label><input type="number" name="stock" min="0" step="1" value="${produit.stock}">
<c:if test="${not empty erreurs.stock}"><p class="error"><c:out value="${erreurs.stock}"/></p></c:if>
<button type="submit">Enregistrer</button> <a href="${pageContext.request.contextPath}/produits">Annuler</a>
</form></div></body></html>
