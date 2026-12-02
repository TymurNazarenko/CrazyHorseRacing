export interface Player {
  UUID: string;
  isPermanentVIP: boolean;
  login: string | null;
  nickname: string;
  playedGames: number;
  temporaryVIPEndingTime: string | null;
  vip: boolean;
  wins: number;
}
