<?php
/**
 * Title: Liste de dépôts
 * Slug: observabilite/liste-depots
 * Categories: observabilite
 * Description: Les derniers dépôts du projet, avec leur type et le lien vers le fichier.
 * Keywords: dépôts, rapports, documents
 *
 * @package observabilite
 */
?>
<!-- wp:query {"queryId":7,"query":{"perPage":4,"pages":0,"offset":0,"postType":"depot","order":"desc","orderBy":"date","inherit":false},"className":"liste-depots"} -->
<div class="wp-block-query liste-depots"><!-- wp:post-template -->
<!-- wp:post-date {"format":"d/m/Y"} /-->

<!-- wp:group {"className":"depot-corps","layout":{"type":"default"}} -->
<div class="wp-block-group depot-corps"><!-- wp:post-title {"level":3,"isLink":true} /-->

<!-- wp:post-terms {"term":"type_depot"} /-->

<!-- wp:post-excerpt {"moreText":"","excerptLength":28} /--></div>
<!-- /wp:group -->

<!-- wp:group {"className":"depot-action","layout":{"type":"flex","orientation":"vertical","justifyContent":"right"},"style":{"spacing":{"blockGap":"0.35rem"}}} -->
<div class="wp-block-group depot-action"><!-- wp:buttons -->
<div class="wp-block-buttons"><!-- wp:button {"className":"is-style-outline","metadata":{"bindings":{"url":{"source":"obs/depot","args":{"key":"url"}}}}} -->
<div class="wp-block-button is-style-outline"><a class="wp-block-button__link wp-element-button">Ouvrir</a></div>
<!-- /wp:button --></div>
<!-- /wp:buttons -->

<!-- wp:paragraph {"className":"depot-format","metadata":{"bindings":{"content":{"source":"obs/depot","args":{"key":"format"}}}}} -->
<p class="depot-format"></p>
<!-- /wp:paragraph --></div>
<!-- /wp:group -->
<!-- /wp:post-template -->

<!-- wp:query-no-results -->
<!-- wp:paragraph -->
<p>Aucun dépôt pour le moment.</p>
<!-- /wp:paragraph -->
<!-- /wp:query-no-results --></div>
<!-- /wp:query -->
