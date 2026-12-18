<?php
/**
 * Thème Observabilité : fonctions.
 *
 * Le thème est un thème « blocs » : la mise en page est dans templates/, parts/ et patterns/,
 * les couleurs et la typographie dans theme.json. Ce fichier ne fait que le strict nécessaire.
 *
 * @package observabilite
 */

if ( ! defined( 'ABSPATH' ) ) {
	exit;
}

define( 'OBSERVABILITE_VERSION', '0.1.0' );

/**
 * Réglages du thème.
 */
function observabilite_setup() {
	add_theme_support( 'editor-styles' );
	add_editor_style( 'style.css' );

	// Les pages ont un résumé : il sert de chapô sous le titre.
	add_post_type_support( 'page', 'excerpt' );
}
add_action( 'after_setup_theme', 'observabilite_setup' );

/**
 * Feuille de style du thème (en plus de theme.json).
 */
function observabilite_styles() {
	wp_enqueue_style( 'observabilite', get_stylesheet_uri(), array(), OBSERVABILITE_VERSION );
}
add_action( 'wp_enqueue_scripts', 'observabilite_styles' );

/**
 * Styles de blocs proposés dans l'éditeur.
 */
function observabilite_block_styles() {
	$styles = array(
		'core/paragraph' => array(
			'surtitre' => 'Surtitre',
			'chapo'    => 'Chapô',
		),
		'core/group'     => array(
			'carte'   => 'Carte',
			'encadre' => 'Encadré',
			'section' => 'Section (filet en haut)',
		),
		'core/image'     => array(
			'capture' => "Capture d'écran",
		),
		'core/list'      => array(
			'points'    => 'Points clés',
			'sans-puce' => 'Sans puce',
		),
	);

	foreach ( $styles as $block => $variants ) {
		foreach ( $variants as $name => $label ) {
			register_block_style( $block, array( 'name' => $name, 'label' => $label ) );
		}
	}
}
add_action( 'init', 'observabilite_block_styles' );

/**
 * Catégorie de compositions du thème.
 */
function observabilite_pattern_categories() {
	register_block_pattern_category( 'observabilite', array( 'label' => 'Observabilité' ) );
}
add_action( 'init', 'observabilite_pattern_categories' );

/**
 * Icône du site par défaut (la marque du projet), tant qu'aucune icône n'est choisie dans le Customizer.
 */
function observabilite_favicon() {
	if ( has_site_icon() ) {
		return;
	}
	printf( '<link rel="icon" href="%s" type="image/svg+xml">' . "\n", esc_url( get_theme_file_uri( 'assets/images/marque.svg' ) ) );
}
add_action( 'wp_head', 'observabilite_favicon' );

/**
 * Pas de script d'émojis : inutile ici, et une requête de moins.
 */
remove_action( 'wp_head', 'print_emoji_detection_script', 7 );
remove_action( 'wp_print_styles', 'print_emoji_styles' );

/**
 * La marque (logo + nom du site), utilisée dans l'en-tête et le pied de page.
 *
 * @param bool $claire Version claire pour un fond sombre.
 * @return string
 */
function observabilite_marque( $claire = false ) {
	$svg = file_get_contents( get_theme_file_path( $claire ? 'assets/images/marque-claire.svg' : 'assets/images/marque.svg' ) ); // phpcs:ignore WordPress.WP.AlternativeFunctions.file_get_contents_file_get_contents
	$svg = str_replace( '<svg ', '<svg aria-hidden="true" focusable="false" ', $svg );
	$svg = preg_replace( '/ role="img" aria-label="[^"]*"/', '', $svg );

	return sprintf(
		'<a class="marque" href="%1$s" rel="home">%2$s<span class="marque__nom">%3$s<small>%4$s</small></span></a>',
		esc_url( home_url( '/' ) ),
		$svg,
		esc_html( get_bloginfo( 'name' ) ),
		esc_html( get_bloginfo( 'description' ) )
	);
}

/**
 * Liens de navigation écrits « /le-projet/ » : on les rend relatifs à l'adresse du site,
 * pour que le site fonctionne aussi dans un sous-dossier (par exemple sur un serveur de l'IUT).
 *
 * @param array $block Bloc analysé.
 * @return array
 */
function observabilite_liens_relatifs( $block ) {
	if ( 'core/navigation-link' === $block['blockName'] && ! empty( $block['attrs']['url'] ) && str_starts_with( $block['attrs']['url'], '/' ) ) {
		$block['attrs']['url'] = home_url( $block['attrs']['url'] );
	}
	return $block;
}
add_filter( 'render_block_data', 'observabilite_liens_relatifs' );

/**
 * Marque le lien de la rubrique en cours (y compris pour un dépôt, rangé sous « Dépôts »).
 *
 * @param string $html  Rendu du lien.
 * @param array  $block Bloc.
 * @return string
 */
function observabilite_lien_actif( $html, $block ) {
	if ( empty( $block['attrs']['url'] ) || str_contains( $html, 'aria-current' ) ) {
		return $html;
	}
	$lien    = trailingslashit( (string) wp_parse_url( $block['attrs']['url'], PHP_URL_PATH ) );
	$courant = trailingslashit( (string) wp_parse_url( home_url( add_query_arg( array() ) ), PHP_URL_PATH ) );
	$accueil = trailingslashit( (string) wp_parse_url( home_url( '/' ), PHP_URL_PATH ) );

	if ( $lien !== $accueil && str_starts_with( $courant, $lien ) ) {
		$html = str_replace( 'class="wp-block-navigation-item__content"', 'class="wp-block-navigation-item__content" aria-current="page"', $html );
	}
	return $html;
}
add_filter( 'render_block_core/navigation-link', 'observabilite_lien_actif', 10, 2 );

/**
 * Sur une page, le chapô vient du résumé écrit à la main : pas de résumé automatique.
 *
 * @param string $html Rendu du bloc.
 * @return string
 */
function observabilite_chapo_page( $html ) {
	if ( 'page' === get_post_type() && ! has_excerpt() ) {
		return '';
	}
	return $html;
}
add_filter( 'render_block_core/post-excerpt', 'observabilite_chapo_page' );
