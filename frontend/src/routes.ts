// Auto-generated — do not edit manually.
// Regenerated on every code-generation run; changes made here will be lost.

export type RoutePath = string & { readonly __routePathBrand: unique symbol };

const asRoute = (path: string): RoutePath => path as RoutePath;

export const ROUTES = {
  MENU: asRoute('/menu'),
  QUIZ_SCORE_QUIZ_SCREEN: asRoute('/quiz-score/quiz-screen'),
} as const;
