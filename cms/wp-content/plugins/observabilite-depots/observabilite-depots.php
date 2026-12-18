<?php
/**
 * Plugin Name: Dépôts du projet
 * Description: Type de contenu « Dépôt » pour les rendus du projet (rapports, présentations, fiches, vidéos, ressources), avec un fichier ou un lien par dépôt.
 * Version: 0.1.0
 * Requires at least: 6.6
 * Requires PHP: 8.1
 * Author: Équipe Stack d'observabilité
 * License: GPL-2.0-or-later
 * Text Domain: observabilite-depots
 *
 * Le contenu est séparé du thème : si l'on change de thème, les dépôts restent.
 *
 * @package observabilite-depots
 */

if ( ! defined( 'ABSPATH' ) ) {
	exit;
}

/**
 * Type de contenu « Dépôt » et taxonomie « Type de dépôt ».
 */
function obs_depots_enregistrer() {
	// La taxonomie est enregistrée avant le type de contenu : ses adresses (/depots/type/...)
	// doivent passer avant celles des dépôts (/depots/...).
	register_taxonomy(
		'type_depot',
		'depot',
		array(
			'labels'            => array(
				'name'          => 'Types de dépôt',
				'singular_name' => 'Type de dépôt',
				'all_items'     => 'Tous les types',
				'edit_item'     => 'Modifier le type',
				'add_new_item'  => 'Ajouter un type',
				'menu_name'     => 'Types',
			),
			'hierarchical'      => true,
			'public'            => true,
			'show_in_rest'      => true,
			'show_admin_column' => true,
			'rewrite'           => array( 'slug' => 'depots/type', 'with_front' => false ),
		)
	);

	register_post_type(
		'depot',
		array(
			'labels'        => array(
				'name'               => 'Dépôts',
				'singular_name'      => 'Dépôt',
				'add_new'            => 'Ajouter',
				'add_new_item'       => 'Ajouter un dépôt',
				'edit_item'          => 'Modifier le dépôt',
				'new_item'           => 'Nouveau dépôt',
				'view_item'          => 'Voir le dépôt',
				'search_items'       => 'Rechercher un dépôt',
				'not_found'          => 'Aucun dépôt',
				'not_found_in_trash' => 'Aucun dépôt dans la corbeille',
				'all_items'          => 'Tous les dépôts',
				'menu_name'          => 'Dépôts',
			),
			'public'        => true,
			'has_archive'   => 'depots',
			'rewrite'       => array( 'slug' => 'depots', 'with_front' => false ),
			'menu_position' => 20,
			'menu_icon'     => 'dashicons-portfolio',
			'show_in_rest'  => true,
			'supports'      => array( 'title', 'editor', 'excerpt', 'author', 'revisions', 'custom-fields' ),
			'template'      => array(
				array( 'core/paragraph', array( 'placeholder' => 'Ce que contient ce dépôt, en deux ou trois phrases.' ) ),
			),
		)
	);

	$meta = array(
		'fichier_id'  => array( 'type' => 'integer', 'description' => 'Fichier de la médiathèque.' ),
		'fichier_url' => array( 'type' => 'string', 'description' => 'Adresse du fichier ou lien externe (vidéo, dépôt GitHub...).' ),
		'periode'     => array( 'type' => 'string', 'description' => 'Période du projet, par exemple « Semaine 51 ».' ),
	);
	foreach ( $meta as $cle => $def ) {
		register_post_meta(
			'depot',
			$cle,
			array(
				'type'          => $def['type'],
				'description'   => $def['description'],
				'single'        => true,
				'show_in_rest'  => true,
				'default'       => 'integer' === $def['type'] ? 0 : '',
				'auth_callback' => static function () {
					return current_user_can( 'edit_posts' );
				},
			)
		);
	}
}
add_action( 'init', 'obs_depots_enregistrer' );

/**
 * Adresse du fichier d'un dépôt : le fichier de la médiathèque s'il y en a un, sinon le lien saisi.
 *
 * @param int $post_id Dépôt.
 * @return string
 */
function obs_depots_url( $post_id ) {
	$id = (int) get_post_meta( $post_id, 'fichier_id', true );
	if ( $id && wp_get_attachment_url( $id ) ) {
		return wp_get_attachment_url( $id );
	}
	return (string) get_post_meta( $post_id, 'fichier_url', true );
}

/**
 * Format lisible du fichier : « PDF · 1,9 Mo », ou « Lien » pour une adresse externe.
 *
 * @param int $post_id Dépôt.
 * @return string
 */
function obs_depots_format( $post_id ) {
	$id = (int) get_post_meta( $post_id, 'fichier_id', true );
	if ( $id && get_attached_file( $id ) && file_exists( get_attached_file( $id ) ) ) {
		$chemin = get_attached_file( $id );
		$ext    = strtoupper( pathinfo( $chemin, PATHINFO_EXTENSION ) );
		$taille = size_format( filesize( $chemin ), 1 );
		$taille = str_replace( array( 'MB', 'KB', 'GB', 'B' ), array( 'Mo', 'Ko', 'Go', 'o' ), $taille );
		return $ext . ' · ' . str_replace( '.', ',', $taille );
	}
	$url = (string) get_post_meta( $post_id, 'fichier_url', true );
	if ( '' === $url ) {
		return '';
	}
	$hote = (string) wp_parse_url( $url, PHP_URL_HOST );
	if ( str_contains( $hote, 'youtu' ) || str_contains( $hote, 'vimeo' ) || str_contains( $hote, 'peertube' ) ) {
		return 'Vidéo';
	}
	if ( str_contains( $hote, 'github' ) ) {
		return 'GitHub';
	}
	return 'Lien';
}

/**
 * Source de liaison de blocs « obs/depot » : permet aux modèles du thème d'afficher
 * le lien de téléchargement et le format sans code PHP dans les modèles.
 */
function obs_depots_source_liaison() {
	if ( ! function_exists( 'register_block_bindings_source' ) ) {
		return;
	}
	register_block_bindings_source(
		'obs/depot',
		array(
			'label'              => 'Dépôt',
			'get_value_callback' => static function ( $args, $block_instance ) {
				$post_id = $block_instance->context['postId'] ?? get_the_ID();
				switch ( $args['key'] ?? '' ) {
					case 'url':
						return obs_depots_url( $post_id );
					case 'format':
						return obs_depots_format( $post_id );
					case 'periode':
						return (string) get_post_meta( $post_id, 'periode', true );
				}
				return null;
			},
			'uses_context'       => array( 'postId', 'postType' ),
		)
	);
}
add_action( 'init', 'obs_depots_source_liaison' );

/**
 * Un bouton ou un paragraphe lié à un dépôt sans fichier n'est pas affiché.
 *
 * @param string   $html     Rendu du bloc.
 * @param array    $block    Bloc.
 * @param WP_Block $instance Instance.
 * @return string
 */
function obs_depots_masquer_vides( $html, $block, $instance ) {
	$liaisons = $block['attrs']['metadata']['bindings'] ?? array();
	foreach ( $liaisons as $liaison ) {
		if ( 'obs/depot' !== ( $liaison['source'] ?? '' ) ) {
			continue;
		}
		$post_id = $instance->context['postId'] ?? get_the_ID();
		$cle     = $liaison['args']['key'] ?? '';
		$valeur  = 'url' === $cle ? obs_depots_url( $post_id ) : ( 'format' === $cle ? obs_depots_format( $post_id ) : get_post_meta( $post_id, $cle, true ) );
		if ( '' === (string) $valeur ) {
			return '';
		}
	}
	return $html;
}
add_filter( 'render_block', 'obs_depots_masquer_vides', 10, 3 );

/**
 * Panneau « Fichier du dépôt » dans l'éditeur.
 */
function obs_depots_editeur() {
	$ecran = get_current_screen();
	if ( ! $ecran || 'depot' !== $ecran->post_type ) {
		return;
	}
	wp_enqueue_media();
	wp_enqueue_script(
		'obs-depots-editeur',
		plugins_url( 'assets/editeur.js', __FILE__ ),
		array( 'wp-plugins', 'wp-editor', 'wp-element', 'wp-components', 'wp-data', 'wp-core-data', 'wp-block-editor', 'wp-html-entities' ),
		'0.1.0',
		true
	);
}
add_action( 'enqueue_block_editor_assets', 'obs_depots_editeur' );

/**
 * Colonnes utiles dans la liste des dépôts de l'administration.
 *
 * @param array $colonnes Colonnes.
 * @return array
 */
function obs_depots_colonnes( $colonnes ) {
	$colonnes['obs_fichier'] = 'Fichier';
	$colonnes['obs_periode'] = 'Période';
	return $colonnes;
}
add_filter( 'manage_depot_posts_columns', 'obs_depots_colonnes' );

/**
 * Contenu des colonnes.
 *
 * @param string $colonne Colonne.
 * @param int    $post_id Dépôt.
 */
function obs_depots_colonnes_contenu( $colonne, $post_id ) {
	if ( 'obs_fichier' === $colonne ) {
		$format = obs_depots_format( $post_id );
		echo $format ? esc_html( $format ) : '<span aria-hidden="true">—</span><span class="screen-reader-text">Aucun fichier</span>';
	}
	if ( 'obs_periode' === $colonne ) {
		echo esc_html( (string) get_post_meta( $post_id, 'periode', true ) );
	}
}
add_action( 'manage_depot_posts_custom_column', 'obs_depots_colonnes_contenu', 10, 2 );

/**
 * À l'activation : types de dépôt par défaut et règles de réécriture.
 */
function obs_depots_activation() {
	obs_depots_enregistrer();
	$types = array(
		'rapport'      => 'Rapport',
		'presentation' => 'Présentation',
		'fiche'        => 'Fiche',
		'video'        => 'Vidéo',
		'ressource'    => 'Ressource technique',
	);
	foreach ( $types as $slug => $nom ) {
		if ( ! term_exists( $slug, 'type_depot' ) ) {
			wp_insert_term( $nom, 'type_depot', array( 'slug' => $slug ) );
		}
	}
	flush_rewrite_rules();
}
register_activation_hook( __FILE__, 'obs_depots_activation' );
register_deactivation_hook( __FILE__, 'flush_rewrite_rules' );

/**
 * Filtres par type de dépôt : [obs_filtres_depots]
 * Affiche « Tout » puis chaque type qui contient au moins un dépôt.
 *
 * @return string
 */
function obs_depots_filtres() {
	$types = get_terms( array( 'taxonomy' => 'type_depot', 'hide_empty' => true ) );
	if ( is_wp_error( $types ) || empty( $types ) ) {
		return '';
	}
	$courant = is_tax( 'type_depot' ) ? get_queried_object_id() : 0;
	$items   = sprintf(
		'<li><a href="%s"%s>Tout</a></li>',
		esc_url( get_post_type_archive_link( 'depot' ) ),
		$courant ? '' : ' aria-current="page"'
	);
	foreach ( $types as $type ) {
		$items .= sprintf(
			'<li><a href="%s"%s>%s</a></li>',
			esc_url( get_term_link( $type ) ),
			$courant === $type->term_id ? ' aria-current="page"' : '',
			esc_html( $type->name )
		);
	}
	return '<nav aria-label="Filtrer par type"><ul class="filtres-depots">' . $items . '</ul></nav>';
}
add_shortcode( 'obs_filtres_depots', 'obs_depots_filtres' );

/**
 * Lien de retour vers la liste des dépôts : [obs_retour_depots]
 *
 * @return string
 */
function obs_depots_retour() {
	return sprintf( '<p class="lien-fleche"><a href="%s">Tous les dépôts</a></p>', esc_url( get_post_type_archive_link( 'depot' ) ) );
}
add_shortcode( 'obs_retour_depots', 'obs_depots_retour' );
