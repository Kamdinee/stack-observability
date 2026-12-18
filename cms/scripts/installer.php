<?php
/**
 * Contenu de départ du site : médias, pages, dépôts et réglages.
 *
 * À lancer avec WP-CLI, une fois WordPress installé :
 *     wp eval-file scripts/installer.php
 *
 * Le script peut être relancé : il met à jour les pages et les dépôts existants au lieu de les dupliquer.
 * Attention : une page modifiée à la main dans WordPress sera écrasée si on le relance.
 *
 * @package observabilite
 */

if ( ! defined( 'ABSPATH' ) ) {
	exit( "À lancer avec : wp eval-file scripts/installer.php\n" );
}

require_once ABSPATH . 'wp-admin/includes/file.php';
require_once ABSPATH . 'wp-admin/includes/media.php';
require_once ABSPATH . 'wp-admin/includes/image.php';

define( 'OBS_MEDIAS', dirname( __DIR__ ) . '/media/' );
define( 'OBS_CONTENU', dirname( __DIR__ ) . '/content/' );

/**
 * Ajoute un fichier du dossier media/ à la médiathèque (une seule fois).
 */
function obs_media( $fichier, $titre, $alt = '' ) {
	$existant = get_posts(
		array(
			'post_type'   => 'attachment',
			'post_status' => 'inherit',
			'meta_key'    => '_obs_source',
			'meta_value'  => $fichier,
			'numberposts' => 1,
			'fields'      => 'ids',
		)
	);
	if ( $existant ) {
		return (int) $existant[0];
	}
	$tmp = wp_tempnam( $fichier );
	copy( OBS_MEDIAS . $fichier, $tmp );
	if ( '' === $titre ) {
		$titre = ucfirst( str_replace( '-', ' ', pathinfo( $fichier, PATHINFO_FILENAME ) ) );
	}
	$id = media_handle_sideload( array( 'name' => $fichier, 'tmp_name' => $tmp ), 0, $titre );
	if ( is_wp_error( $id ) ) {
		WP_CLI::warning( "$fichier : " . $id->get_error_message() );
		return 0;
	}
	update_post_meta( $id, '_obs_source', $fichier );
	// Préfixe le slug du média pour qu'il ne prenne pas l'adresse d'une page (« architecture » par exemple).
	wp_update_post( array( 'ID' => $id, 'post_name' => 'media-' . sanitize_title( pathinfo( $fichier, PATHINFO_FILENAME ) ) ) );
	if ( $alt ) {
		update_post_meta( $id, '_wp_attachment_image_alt', $alt );
	}
	WP_CLI::log( "Média ajouté : $fichier" );
	return (int) $id;
}

/**
 * Remplace les repères {{home}}, {{url:fichier}} et {{id:fichier}} dans un contenu.
 */
function obs_contenu( $nom ) {
	$html = file_get_contents( OBS_CONTENU . $nom );
	$html = str_replace( '{{home}}', untrailingslashit( home_url() ), $html );
	return preg_replace_callback(
		'/\{\{(url|id):([^}]+)\}\}/',
		static function ( $m ) {
			$id = obs_media( $m[2], '' );
			return 'url' === $m[1] ? wp_get_attachment_url( $id ) : (string) $id;
		},
		$html
	);
}

/**
 * Premier administrateur du site : auteur des contenus de départ.
 */
function obs_auteur() {
	$admins = get_users( array( 'role' => 'administrator', 'number' => 1, 'fields' => 'ID' ) );
	return $admins ? (int) $admins[0] : 1;
}

/**
 * Crée ou met à jour un contenu repéré par son slug.
 */
function obs_publier( $type, $slug, $donnees ) {
	$trouve   = get_posts(
		array(
			'post_type'   => $type,
			'name'        => $slug,
			'post_status' => 'any',
			'numberposts' => 1,
		)
	);
	$existant = $trouve ? $trouve[0] : null;
	$post     = array_merge(
		array(
			'post_type'   => $type,
			'post_name'   => $slug,
			'post_status' => 'publish',
			'post_author' => obs_auteur(),
		),
		$donnees
	);
	if ( $existant ) {
		$post['ID'] = $existant->ID;
		$id         = wp_update_post( wp_slash( $post ), true );
	} else {
		$id = wp_insert_post( wp_slash( $post ), true );
	}
	if ( is_wp_error( $id ) ) {
		WP_CLI::error( "$slug : " . $id->get_error_message() );
	}
	WP_CLI::log( ( $existant ? 'Mis à jour' : 'Créé' ) . " : $type/$slug" );
	return (int) $id;
}

// ------------------------------------------------------------------ Réglages
update_option( 'blogname', "Stack d'observabilité" );
update_option( 'blogdescription', 'Projet tutoré · IUT Nancy-Charlemagne' );
update_option( 'timezone_string', 'Europe/Paris' );
update_option( 'date_format', 'j F Y' );
update_option( 'time_format', 'H:i' );
update_option( 'start_of_week', 1 );
update_option( 'default_comment_status', 'closed' );
update_option( 'default_ping_status', 'closed' );
update_option( 'WPLANG', 'fr_FR' );
update_option( 'blog_public', 0 );
update_option( 'wp_attachment_pages_enabled', 0 ); // Pas de page dédiée pour chaque média. // Pas d'indexation tant que le site n'est pas terminé.

// Contenus d'exemple de WordPress.
foreach ( array( 'hello-world' => 'post', 'sample-page' => 'page', 'privacy-policy' => 'page', 'bonjour-tout-le-monde' => 'post', 'page-d-exemple' => 'page' ) as $slug => $type ) {
	$p = get_posts( array( 'post_type' => $type, 'name' => $slug, 'post_status' => 'any', 'numberposts' => 1 ) );
	$p = $p ? $p[0] : null;
	if ( $p ) {
		wp_delete_post( $p->ID, true );
	}
}

$confidentialite = (int) get_option( 'wp_page_for_privacy_policy' );
if ( $confidentialite && get_post( $confidentialite ) && 'draft' === get_post_status( $confidentialite ) ) {
	wp_delete_post( $confidentialite, true );
}

// ------------------------------------------------------------------ Pages
$pages = array(
	array( 'accueil', 'Accueil', '', 'accueil.html', 0 ),
	array( 'le-projet', 'Le projet', "Le contexte, le besoin et le périmètre du projet, tels que définis dans notre analyse des besoins.", 'le-projet.html', 1 ),
	array( 'architecture', 'Architecture', "Comment l'application et la stack sont découpées, et comment une requête circule d'un service à l'autre.", 'architecture.html', 2 ),
	array( 'avancement', 'Avancement', 'Les grandes étapes du projet, ce qui est fait et ce qui reste à faire.', 'avancement.html', 3 ),
	array( 'demonstrations', 'Démonstrations', 'Les vidéos de démonstration de la stack, ajoutées au fil du développement.', 'demonstrations.html', 4 ),
	array( 'ressources', 'Ressources', 'Informations techniques et aides : lancer le projet, rejouer le test, comprendre les outils.', 'ressources.html', 5 ),
	array( 'equipe', 'Équipe', 'Cinq étudiants de BUT 3 Informatique à l’IUT Nancy-Charlemagne.', 'equipe.html', 6 ),
);
foreach ( $pages as $p ) {
	list( $slug, $titre, $chapo, $fichier, $ordre ) = $p;
	$id = obs_publier(
		'page',
		$slug,
		array(
			'post_title'   => $titre,
			'post_excerpt' => $chapo,
			'post_content' => obs_contenu( $fichier ),
			'menu_order'   => $ordre,
		)
	);
	if ( 'accueil' === $slug ) {
		update_option( 'show_on_front', 'page' );
		update_option( 'page_on_front', $id );
	}
}

// ------------------------------------------------------------------ Dépôts
$depots = array(
	array(
		'slug'    => 'depot-github',
		'titre'   => 'Dépôt GitHub du projet',
		'type'    => 'ressource',
		'resume'  => 'Le code du projet : la configuration de la stack, les services Spring Boot et ce site.',
		'contenu' => 'depot-github.html',
		'lien'    => 'https://github.com/Kamdinee/stack-observability',
		'periode' => 'Tout le projet',
		'date'    => '2026-12-07 10:00:00',
	),
	array(
		'slug'    => 'presentation-analyse-des-besoins',
		'titre'   => "Présentation de l'analyse des besoins",
		'type'    => 'presentation',
		'resume'  => "Le support de la présentation de début de semaine 51 : quoi, pourquoi, comment, puis l'organisation.",
		'contenu' => 'depot-presentation.html',
		'fichier' => 'presentation-analyse-des-besoins.pdf',
		'periode' => 'Semaine 51',
		'date'    => '2026-12-14 09:00:00',
	),
	array(
		'slug'    => 'rapport-analyse-des-besoins',
		'titre'   => "Rapport d'analyse des besoins",
		'type'    => 'rapport',
		'resume'  => "Version finale : besoins techniques et métier, cas d'usage, scénarios et architecture.",
		'contenu' => 'depot-rapport.html',
		'fichier' => 'rapport-analyse-des-besoins.pdf',
		'periode' => 'Semaine 51',
		'date'    => '2026-12-17 20:00:00',
	),
	array(
		'slug'    => 'test-services-a-et-b',
		'titre'   => 'Test de la stack avec les services A et B',
		'type'    => 'fiche',
		'resume'  => 'Premier test de bout en bout : traces, logs, métriques et circuit breaker, sur deux services de test.',
		'contenu' => 'depot-fiche.html',
		'fichier' => 'fiche-test-services-a-b.pdf',
		'periode' => 'Semaine 51',
		'date'    => '2026-12-18 03:00:00',
	),
);
foreach ( $depots as $d ) {
	$id = obs_publier(
		'depot',
		$d['slug'],
		array(
			'post_title'    => $d['titre'],
			'post_excerpt'  => $d['resume'],
			'post_content'  => obs_contenu( $d['contenu'] ),
			'post_date'     => $d['date'],
			'post_date_gmt' => get_gmt_from_date( $d['date'] ),
		)
	);
	wp_set_object_terms( $id, $d['type'], 'type_depot' );
	update_post_meta( $id, 'periode', $d['periode'] );
	if ( ! empty( $d['fichier'] ) && file_exists( OBS_MEDIAS . $d['fichier'] ) ) {
		update_post_meta( $id, 'fichier_id', obs_media( $d['fichier'], $d['titre'] ) );
	}
	if ( ! empty( $d['lien'] ) ) {
		update_post_meta( $id, 'fichier_url', $d['lien'] );
	}
}

// Descriptions des types de dépôt (affichées sur leur page).
$descriptions = array(
	'rapport'      => 'Les rapports rendus au fil du projet.',
	'presentation' => 'Les supports de nos présentations.',
	'fiche'        => "Les fiches courtes envoyées au tuteur pour faire le point.",
	'video'        => 'Les vidéos de démonstration de la stack.',
	'ressource'    => 'Le code et les ressources techniques du projet.',
);
foreach ( $descriptions as $slug => $texte ) {
	$terme = get_term_by( 'slug', $slug, 'type_depot' );
	if ( $terme ) {
		wp_update_term( $terme->term_id, 'type_depot', array( 'description' => $texte ) );
	}
}

flush_rewrite_rules();
WP_CLI::success( 'Contenu du site en place.' );
