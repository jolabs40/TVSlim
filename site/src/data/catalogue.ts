// The app catalogue, read from the repository at build time, so the package pages say nothing TV Slim
// does not say itself. The French overlay applies like `Catalogue.traduit()`: a missing translation falls
// back to English.

import base from '../../../TVSlim/core/src/main/assets/catalogue.json';
import frJson from '../../../TVSlim/core/src/main/assets/catalogue-fr.json';
import type { Lang } from '../site';

export type RiskLevel = 'aucun' | 'faible' | 'moyen' | 'eleve';

export interface PackageEntry {
  packageName: string;
  name: string;
  description: string;
  category: string;
  risk: RiskLevel;
  brand: string;
  sideEffect?: string;
  sizeMb?: number;
  tested: boolean;
  /** Models on which others' lists disable this untested entry without trouble; 0 when unconfirmed. */
  confirmations: number;
}

export interface ProtectedPackage {
  packageName: string;
  reason: string;
  brand: string;
}

export interface Profile {
  id: string;
  name: string;
  description: string;
  categories: string[];
}

/** An entry as written in catalogue.json, whose keys stay in French. */
interface RawEntry {
  paquet: string;
  nom: string;
  description: string;
  categorie: string;
  risque?: RiskLevel;
  marque?: string;
  effetDeBord?: string;
  tailleMo?: number;
  eprouve?: boolean;
  confirmations?: number;
}

const frOverlay = frJson as unknown as {
  entrees: Record<string, { nom?: string; description?: string; effetDeBord?: string }>;
  categories: Record<string, string>;
  profils: Record<string, { nom?: string; description?: string }>;
  proteges: Record<string, string>;
};

/** Protected packages have no brand in the catalogue, so it is derived from the package name. */
const PREFIXES: [RegExp, string][] = [
  [/^com\.tcl\.|^com\.tvos\.|^com\.tpa\./, 'TCL'],
  [/^org\.droidtv\.|^com\.tpv\./, 'Philips'],
  [/^com\.nvidia\./, 'NVIDIA'],
  [/^com\.sony\./, 'Sony'],
  [/^com\.mediatek\./, 'MediaTek'],
  [/^com\.realtek\./, 'Realtek'],
  [/^com\.droidlogic\./, 'Amlogic'],
  [/^com\.xiaomi\.|^mitv\.|^com\.mitv\.|^com\.mi\.|^com\.miui\.|^com\.duokan\./, 'Xiaomi'],
  [/^com\.hisense\.|^com\.vt\.|^com\.vidaa\.|^net\.vidaatv\./, 'Hisense'],
  [/^com\.homwee\./, 'Changhong'],
  [/^com\.smartdevice\./i, 'Skyworth'],
  [/^com\.xgimi\./, 'XGIMI'],
  [/^com\.panasonic\./, 'Panasonic'],
  [/^com\.heytap\.|^com\.oneplus\.|^oneplus\./, 'OnePlus'],
  [/^com\.vestel\./, 'Vestel'],
  [/^com\.cvte\./, 'CVTE'],
  [/^com\.haier\.|^com\.haierubic\.|^it\.hon\./, 'Haier'],
  [/^fr\.freebox\.|^fr\.free\.|^net\.oqee\.|^com\.nes\./, 'Freebox'],
  [/^com\.gretzky\.|^com\.onn\./, 'onn'],
  [/^com\.jmgo\./, 'JMGO'],
  [/^com\.verizon\./, 'Verizon'],
  [/^com\.google\./, 'Google'],
  [/^com\.android\.|^android$/, 'AOSP'],
];

export const brandOf = (packageName: string) => PREFIXES.find(([re]) => re.test(packageName))?.[1] ?? 'Third party';

/** Display order: device makers first, Android and third parties last. A brand missing here is left off the package list. */
export const BRAND_ORDER = [
  'TCL', 'Philips', 'Sony', 'NVIDIA', 'Xiaomi', 'Hisense', 'Changhong', 'Skyworth', 'Panasonic', 'XGIMI', 'JMGO',
  'OnePlus', 'SCBC', 'MOKA', 'JVC', 'Vestel', 'CVTE', 'Haier', 'Sharp', 'HKC', 'TP Vision', 'SDMC', 'Freebox', 'onn',
  'Verizon', 'MediaTek', 'Realtek', 'Amlogic', 'Google', 'AOSP', 'Third party',
];

/** Brands of BRAND_ORDER that make neither televisions nor boxes. */
const NOT_MAKERS = new Set(['MediaTek', 'Realtek', 'Amlogic', 'Google', 'AOSP', 'Third party']);

export const brandName = (brand: string, lang: Lang) =>
  brand === 'AOSP' ? 'Android (AOSP)' : brand === 'Third party' ? (lang === 'fr' ? 'Éditeurs tiers' : 'Third-party apps') : brand;

/** "A, B and C", without the serial comma, like the rest of the English pages. */
export const listOf = (items: string[], lang: Lang) =>
  new Intl.ListFormat(lang === 'fr' ? 'fr' : 'en-GB', { type: 'conjunction' }).format(items);

export function catalogue(lang: Lang) {
  const fr = lang === 'fr';
  const entries: PackageEntry[] = (base.entrees as RawEntry[]).map((e) => {
    const t = fr ? frOverlay.entrees[e.paquet] ?? {} : {};
    return {
      packageName: e.paquet,
      name: t.nom ?? e.nom,
      description: t.description ?? e.description,
      category: e.categorie,
      risk: e.risque ?? 'faible',
      brand: e.marque || brandOf(e.paquet),
      sideEffect: t.effetDeBord ?? e.effetDeBord,
      sizeMb: e.tailleMo,
      tested: e.eprouve ?? true,
      confirmations: e.eprouve === false ? e.confirmations ?? 0 : 0,
    };
  });
  const protectedPackages: ProtectedPackage[] = base.proteges.map((p) => ({
    packageName: p.paquet,
    reason: (fr ? frOverlay.proteges[p.paquet] : undefined) ?? p.raison,
    brand: brandOf(p.paquet),
  }));
  const categories = new Map(
    base.categories.map((c) => [c.id, (fr ? frOverlay.categories[c.id] : undefined) ?? c.nom]),
  );
  const profiles: Profile[] = base.profils.map((p) => ({
    id: p.id,
    name: (fr ? frOverlay.profils[p.id]?.nom : undefined) ?? p.nom,
    description: (fr ? frOverlay.profils[p.id]?.description : undefined) ?? p.description,
    categories: p.categories,
  }));
  /** The profile that selects this package; none for an untested entry that others have not confirmed. */
  const profileOf = (e: PackageEntry) =>
    e.tested || e.confirmations > 0 ? profiles.find((p) => p.categories.includes(e.category)) : undefined;
  /** TV and box makers that have entries, in display order. */
  const makers = BRAND_ORDER.filter((b) => !NOT_MAKERS.has(b) && entries.some((e) => e.brand === b));
  /** Makers none of whose entries TV Slim has tried. */
  const untestedMakers = makers.filter((b) => entries.every((e) => e.brand !== b || !e.tested));
  return { entries, protectedPackages, categories, profiles, profileOf, makers, untestedMakers };
}

/** Every package id that gets a page: entries and protected packages. */
export const allPackageIds = () => [...base.entrees.map((e) => e.paquet), ...base.proteges.map((p) => p.paquet)];
