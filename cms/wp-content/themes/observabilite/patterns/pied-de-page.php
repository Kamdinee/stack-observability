<?php
/**
 * Title: Pied de page
 * Slug: observabilite/pied-de-page
 * Inserter: no
 *
 * @package observabilite
 */
?>
<!-- wp:group {"className":"site-footer","style":{"spacing":{"padding":{"top":"var:preset|spacing|60","bottom":"var:preset|spacing|60"}}},"layout":{"type":"constrained"}} -->
<div class="wp-block-group site-footer" style="padding-top:var(--wp--preset--spacing--60);padding-bottom:var(--wp--preset--spacing--60)"><!-- wp:columns {"align":"wide","style":{"spacing":{"blockGap":{"left":"var:preset|spacing|60"}}}} -->
<div class="wp-block-columns alignwide"><!-- wp:column {"width":"55%"} -->
<div class="wp-block-column" style="flex-basis:55%"><!-- wp:pattern {"slug":"observabilite/marque"} /-->

<!-- wp:paragraph {"style":{"spacing":{"margin":{"top":"1rem"}}}} -->
<p style="margin-top:1rem">Projet tutoré de BUT 3 Informatique, IUT Nancy-Charlemagne, 2026-2027.<br>Kazel Hamidouni, Ilyass Dghissi, Saad Moubine, Kamdine Hassanzadeh, Lucas Vidiri.<br>Tuteur : Oliver Perrin.</p>
<!-- /wp:paragraph --></div>
<!-- /wp:column -->

<!-- wp:column -->
<div class="wp-block-column"><!-- wp:html -->
<nav aria-label="Liens du pied de page"><ul class="liens-pied">
<li><a href="<?php echo esc_url( home_url( '/le-projet/' ) ); ?>">Le projet</a></li>
<li><a href="<?php echo esc_url( home_url( '/architecture/' ) ); ?>">Architecture</a></li>
<li><a href="<?php echo esc_url( home_url( '/avancement/' ) ); ?>">Avancement</a></li>
<li><a href="<?php echo esc_url( home_url( '/demonstrations/' ) ); ?>">Démonstrations</a></li>
<li><a href="<?php echo esc_url( home_url( '/depots/' ) ); ?>">Dépôts</a></li>
<li><a href="<?php echo esc_url( home_url( '/ressources/' ) ); ?>">Ressources</a></li>
<li><a href="<?php echo esc_url( home_url( '/equipe/' ) ); ?>">Équipe</a></li>
<li><a href="https://github.com/Kamdinee/stack-observability">GitHub</a></li>
</ul></nav>
<!-- /wp:html --></div>
<!-- /wp:column --></div>
<!-- /wp:columns --></div>
<!-- /wp:group -->
