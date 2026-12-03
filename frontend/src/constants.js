/** Libellés et petites fonctions d'affichage partagés par les écrans. */

export const ROLES = {
  ADMIN: 'Administrateur',
  RESPONSABLE_SERVICE: 'Responsable Service Recouvrement',
  RESPONSABLE_RECOUVREMENT: 'Responsable Recouvrement',
  AGENT_RECOUVREMENT: 'Agent de recouvrement',
  CONTROLEUR_FINANCIER: 'Contrôleur financier',
  AVOCAT: 'Avocat (cabinet)',
}

/** Profils internes de la banque qui travaillent sur les données métier (l'Administrateur n'y a pas accès). */
export const PROFILS_METIER = [
  'RESPONSABLE_SERVICE',
  'RESPONSABLE_RECOUVREMENT',
  'AGENT_RECOUVREMENT',
  'CONTROLEUR_FINANCIER',
]

export const TYPES_CLIENT = {
  PERSONNE_PHYSIQUE: 'Personne physique',
  PERSONNE_MORALE: 'Personne morale',
}

/** Statuts du dossier, dans l'ordre du cycle de vie, avec la couleur de leur pastille. */
export const STATUTS_DOSSIER = {
  AMIABLE: { label: 'Amiable', color: 'info' },
  AMIABLE_RELANCE_1: { label: 'Amiable – relance 1', color: 'info' },
  AMIABLE_RELANCE_2: { label: 'Amiable – relance 2', color: 'warning' },
  CONTENTIEUX_CABINET: { label: 'Contentieux – cabinet', color: 'secondary' },
  CONTENTIEUX_JUSTICE: { label: 'Contentieux – justice', color: 'error' },
  CLOTURE_SOLDE: { label: 'Clôturé – soldé', color: 'success' },
  CLOTURE_IRRECOUVRABLE: { label: 'Clôturé – irrécouvrable', color: 'default' },
}

export const estCloture = (statut) => statut?.startsWith('CLOTURE')

export const TYPES_GARANTIE = {
  HYPOTHEQUE: 'Hypothèque',
  DOMICILIATION_SALAIRE: 'Domiciliation de salaire',
  ASSURANCE_CREDIT: 'Assurance crédit',
  NANTISSEMENT_PARTS_SOCIALES: 'Nantissement de parts sociales',
  NANTISSEMENT_FONDS_COMMERCE: 'Nantissement de fonds de commerce',
}

export const ACTIONS_AUDIT = {
  CONNEXION: 'Connexion',
  CREATION_UTILISATEUR: "Création d'utilisateur",
  MODIFICATION_UTILISATEUR: "Modification d'utilisateur",
  ACTIVATION_UTILISATEUR: 'Activation de compte',
  DESACTIVATION_UTILISATEUR: 'Désactivation de compte',
  CREATION_CABINET: 'Création de cabinet',
  MODIFICATION_CABINET: 'Modification de cabinet',
  SUPPRESSION_CABINET: 'Suppression de cabinet',
  CREATION_CLIENT: 'Création de client',
  MODIFICATION_CLIENT: 'Modification de client',
  CREATION_DOSSIER: 'Création de dossier',
  MODIFICATION_DOSSIER: 'Modification de dossier',
  AFFECTATION_AGENT: 'Affectation à un agent',
  AJOUT_GARANTIE: 'Ajout de garantie',
  SUPPRESSION_GARANTIE: 'Suppression de garantie',
}

export const ENTITES_AUDIT = {
  Utilisateur: 'Utilisateur',
  CabinetAvocat: 'Cabinet',
  Client: 'Client',
  Dossier: 'Dossier',
}

const FORMAT_MONTANT = new Intl.NumberFormat('fr-FR', {
  style: 'currency',
  currency: 'MAD',
  currencyDisplay: 'code',
})

export function formatMontant(valeur) {
  if (valeur === null || valeur === undefined || valeur === '') {
    return '—'
  }
  // Espace insécable normale entre les milliers (l'espace fine par défaut est peu visible)
  return FORMAT_MONTANT.format(Number(valeur)).replace(/ /g, ' ')
}

/** "2026-11-12" → "12/11/2026" (sans passer par Date, pour éviter tout décalage de fuseau horaire). */
export function formatDate(valeur) {
  if (!valeur) {
    return '—'
  }
  const [annee, mois, jour] = valeur.slice(0, 10).split('-')
  return `${jour}/${mois}/${annee}`
}

/** "2026-12-02T09:15:42.123" → "02/12/2026 09:15". */
export function formatDateHeure(valeur) {
  if (!valeur) {
    return '—'
  }
  return `${formatDate(valeur)} ${valeur.slice(11, 16)}`
}

/** Date du jour au format des champs date (AAAA-MM-JJ), selon l'heure locale. */
export function aujourdhui() {
  const date = new Date()
  const mois = String(date.getMonth() + 1).padStart(2, '0')
  const jour = String(date.getDate()).padStart(2, '0')
  return `${date.getFullYear()}-${mois}-${jour}`
}

/** Entrées du menu latéral selon le rôle (principe du moindre privilège). */
export function menuPour(role) {
  switch (role) {
    case 'ADMIN':
      return [
        { to: '/utilisateurs', label: 'Utilisateurs' },
        { to: '/cabinets', label: "Cabinets d'avocats" },
        { to: '/audit', label: "Journal d'audit" },
      ]
    case 'AGENT_RECOUVREMENT':
      return [
        { to: '/dossiers', label: 'Mes dossiers' },
        { to: '/clients', label: 'Clients' },
      ]
    case 'AVOCAT':
      return [{ to: '/dossiers', label: 'Dossiers du cabinet' }]
    case 'RESPONSABLE_SERVICE':
      return [
        { to: '/dossiers', label: 'Dossiers' },
        { to: '/clients', label: 'Clients' },
        { to: '/cabinets', label: "Cabinets d'avocats" },
      ]
    default:
      return [
        { to: '/dossiers', label: 'Dossiers' },
        { to: '/clients', label: 'Clients' },
      ]
  }
}

/** Page d'accueil après connexion. */
export const accueilPour = (role) => (role === 'ADMIN' ? '/utilisateurs' : '/dossiers')
