<?php
/**
 * Title: Trace d'exemple
 * Slug: observabilite/trace
 * Categories: observabilite
 * Description: Une trace dessinée comme dans Grafana Tempo : chaque barre est une étape de la requête.
 * Keywords: trace, tempo, schéma
 *
 * Les valeurs viennent d'une vraie trace de notre premier test (services A et B).
 *
 * @package observabilite
 */
?>
<!-- wp:html -->
<figure class="trace-demo" aria-label="Exemple de trace : la requête passe par le service A pendant 5,65 ms, qui appelle le service B pendant 1,96 ms">
	<div class="trace-demo__entete"><span class="trace-demo__type">Trace</span><span class="trace-demo__nom">GET /api/a/appel</span><span class="trace-demo__total">5,65 ms</span></div>
	<div class="trace-demo__axe" aria-hidden="true"><span></span><span class="trace-demo__graduations"><span>0</span><span>2,8 ms</span><span>5,65 ms</span></span><span></span></div>
	<ol class="trace-demo__spans">
		<li style="--debut:0%;--largeur:100%"><span class="trace-demo__service"><b>service-a</b> GET /api/a/appel</span><span class="trace-demo__piste"><span class="trace-demo__barre"></span></span><span class="trace-demo__duree">5,65 ms</span></li>
		<li class="niveau-2" style="--debut:20%;--largeur:54%"><span class="trace-demo__service"><b>service-a</b> appel sortant</span><span class="trace-demo__piste"><span class="trace-demo__barre"></span></span><span class="trace-demo__duree">3,05 ms</span></li>
		<li class="niveau-3 est-signal" style="--debut:31%;--largeur:35%"><span class="trace-demo__service"><b>service-b</b> GET /api/b/bonjour</span><span class="trace-demo__piste"><span class="trace-demo__barre"></span></span><span class="trace-demo__duree">1,96 ms</span></li>
	</ol>
	<figcaption>Une trace réelle de notre premier test : la requête entre dans le service A, qui appelle le service B.</figcaption>
</figure>
<!-- /wp:html -->
