/**
 * Panneau « Fichier du dépôt » dans la barre latérale de l'éditeur.
 * Écrit sans étape de compilation : il utilise directement les bibliothèques de WordPress.
 */
( function ( wp ) {
	const { createElement: el, Fragment } = wp.element;
	const { registerPlugin } = wp.plugins;
	const Panneau = ( wp.editor && wp.editor.PluginDocumentSettingPanel ) || wp.editPost.PluginDocumentSettingPanel;
	const { TextControl, Button, BaseControl } = wp.components;
	const { useSelect } = wp.data;
	const { useEntityProp } = wp.coreData;
	const { MediaUpload, MediaUploadCheck } = wp.blockEditor;
	const { decodeEntities } = wp.htmlEntities;

	function FichierDepot() {
		const typeContenu = useSelect( ( select ) => select( 'core/editor' ).getCurrentPostType(), [] );
		const [ meta, setMeta ] = useEntityProp( 'postType', typeContenu, 'meta' );
		const idFichier = meta && meta.fichier_id ? meta.fichier_id : 0;
		const fichier = useSelect( ( select ) => ( idFichier ? select( 'core' ).getMedia( idFichier ) : null ), [ idFichier ] );
		if ( typeContenu !== 'depot' || ! meta ) {
			return null;
		}
		const modifier = ( cle, valeur ) => setMeta( { ...meta, [ cle ]: valeur } );

		return el(
			Panneau,
			{ name: 'obs-fichier-depot', title: 'Fichier du dépôt', initialOpen: true },
			el(
				BaseControl,
				{ id: 'obs-fichier', label: 'Fichier de la médiathèque', help: 'Rapport, présentation ou fiche au format PDF de préférence.' },
				el(
					'div',
					{ style: { display: 'flex', gap: '8px', flexWrap: 'wrap', alignItems: 'center' } },
					fichier ? el( 'span', { style: { wordBreak: 'break-all' } }, fichier.title && fichier.title.rendered ? decodeEntities( fichier.title.rendered ) : fichier.source_url ) : null,
					el(
						MediaUploadCheck,
						null,
						el( MediaUpload, {
							onSelect: ( media ) => modifier( 'fichier_id', media.id ),
							value: meta.fichier_id || undefined,
							render: ( { open } ) => el( Button, { variant: 'secondary', onClick: open }, meta.fichier_id ? 'Remplacer' : 'Choisir un fichier' ),
						} )
					),
					meta.fichier_id ? el( Button, { variant: 'tertiary', isDestructive: true, onClick: () => modifier( 'fichier_id', 0 ) }, 'Retirer' ) : null
				)
			),
			el( TextControl, {
				label: 'Ou un lien',
				help: 'Pour une vidéo ou une page externe. Ignoré si un fichier est choisi.',
				type: 'url',
				value: meta.fichier_url || '',
				onChange: ( v ) => modifier( 'fichier_url', v ),
				__nextHasNoMarginBottom: true,
			} ),
			el( 'div', { style: { height: '12px' } } ),
			el( TextControl, {
				label: 'Période',
				help: 'Par exemple : Semaine 51.',
				value: meta.periode || '',
				onChange: ( v ) => modifier( 'periode', v ),
				__nextHasNoMarginBottom: true,
			} )
		);
	}

	registerPlugin( 'obs-fichier-depot', { render: FichierDepot } );
} )( window.wp );
