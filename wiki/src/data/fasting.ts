// The GOARCH fast levels, strictest first, with what each allows.

export interface FastLevelInfo {
  label: string;
  allows: Record<FoodClass, boolean>;
}

export const FOOD_CLASSES = {
  meat: 'Meat',
  dairy: 'Dairy, eggs',
  fish: 'Fish',
  wineOil: 'Wine, oil',
} as const;
export type FoodClass = keyof typeof FOOD_CLASSES;

export const FAST_LEVELS = {
  strict: { label: 'Strict', allows: { meat: false, dairy: false, fish: false, wineOil: false } },
  wine: { label: 'Wine & oil', allows: { meat: false, dairy: false, fish: false, wineOil: true } },
  fish: { label: 'Fish', allows: { meat: false, dairy: false, fish: true, wineOil: true } },
  dairy: { label: 'Dairy', allows: { meat: false, dairy: true, fish: true, wineOil: true } },
  free: { label: 'Fast-free', allows: { meat: true, dairy: true, fish: true, wineOil: true } },
} satisfies Record<string, FastLevelInfo>;
export type FastLevel = keyof typeof FAST_LEVELS;
