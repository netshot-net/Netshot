export type GroupedHardwareSupportStat = {
  /** The day (YYYY-MM-DD, null: no date). */
  date: string | null;
  eos: number;
  eol: number;
};
