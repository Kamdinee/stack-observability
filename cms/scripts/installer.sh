#!/bin/bash
# Installe WordPress puis le contenu de départ du site.
# À lancer depuis le dossier cms/ :
#   docker compose run --rm wpcli bash scripts/installer.sh
set -e

URL="${SITE_URL:-http://localhost:8080}"
WP="wp --path=/var/www/html"

if ! $WP core is-installed 2>/dev/null; then
  echo "Installation de WordPress..."
  $WP core install \
    --url="$URL" \
    --title="Stack d'observabilité" \
    --admin_user="${ADMIN_USER:-admin}" \
    --admin_password="${ADMIN_PASSWORD:-admin}" \
    --admin_email="${ADMIN_EMAIL:-admin@example.com}" \
    --locale=fr_FR \
    --skip-email
fi

# Interface en français (nécessite Internet ; on continue si ça échoue).
$WP language core install fr_FR --activate || echo "Langue française non installée, on continue en anglais."

$WP theme activate observabilite
$WP plugin activate observabilite-depots
$WP rewrite structure '/%postname%/'

$WP eval-file scripts/installer.php
$WP rewrite flush

echo
echo "Site prêt : $URL  (administration : $URL/wp-admin, identifiant ${ADMIN_USER:-admin})"
