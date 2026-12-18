<?php
/**
 * Title: Incident rejoué (trace et log)
 * Slug: observabilite/incident
 * Categories: observabilite
 * Description: Ce que la stack a montré pendant notre test des services A et B : une trace lente, puis l'ouverture du circuit breaker.
 * Keywords: trace, log, circuit breaker, accueil
 *
 * Toutes les valeurs viennent du test du 18 décembre 2026 (captures de Tempo et de Loki).
 *
 * @package observabilite
 */
?>
<!-- wp:html -->
<figure class="incident" aria-label="Trace du test : le service A abandonne au bout de 2,01 secondes avec une erreur 502, alors que le service B répond après 3 secondes. Puis, après plusieurs échecs, le circuit breaker s'ouvre à 02:46:12.">
	<div class="incident__panneau">
		<div class="incident__titre"><span class="etiquette">Tempo</span><b>GET /api/a/appel</b><span class="incident__erreur">502</span><span class="incident__total">2,01 s</span></div>
		<div class="incident__grille">
			<div class="incident__axe" aria-hidden="true"><span>0</span><span>1 s</span><span>2 s</span><span>3 s</span></div>
			<ol class="incident__spans">
				<li style="--d:0%;--l:67%"><span class="nom"><b>service-a</b> GET /api/a/appel</span><span class="piste"><i></i></span><span class="duree">2,01 s</span></li>
				<li class="n2" style="--d:0.2%;--l:66.8%"><span class="nom"><b>service-a</b> appel sortant</span><span class="piste"><i></i></span><span class="duree">2,01 s</span></li>
				<li class="n3 b" style="--d:0.4%;--l:99.6%"><span class="nom"><b>service-b</b> GET /api/b/bonjour</span><span class="piste"><i></i></span><span class="duree">3 s</span></li>
			</ol>
			<div class="incident__coupure" aria-hidden="true"><span>A abandonne</span></div>
		</div>
	</div>
	<div class="incident__panneau incident__panneau--logs">
		<div class="incident__titre"><span class="etiquette">Loki</span><b>service-a</b></div>
		<p class="incident__log"><time>02:46:12</time><span class="niv">WARN</span><span>Circuit breaker vers B : CLOSED → OPEN</span></p>
		<p class="incident__log"><time>02:46:27</time><span class="niv">WARN</span><span>Circuit breaker vers B : OPEN → HALF_OPEN</span></p>
	</div>
	<figcaption>Notre test du 18 décembre, tel que la stack l'a vu. B est ralenti de 3 s : A abandonne au bout de 2 s. Puis B tombe en panne : après deux échecs, A arrête de l'appeler.</figcaption>
</figure>
<!-- /wp:html -->
