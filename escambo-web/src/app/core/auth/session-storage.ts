import { Session } from '../api/models';

const KEY = 'escambo.session';

export interface StoredSession {
  session: Session;
  expiresAt: number;
}

/** sessionStorage: a sessão termina ao fechar a aba (aparelhos compartilhados). */
export const sessionStore = {
  read(now = Date.now()): StoredSession | null {
    try {
      const raw = globalThis.sessionStorage?.getItem(KEY);
      const stored = raw ? (JSON.parse(raw) as StoredSession) : null;
      return stored && stored.expiresAt > now ? stored : null;
    } catch {
      return null;
    }
  },
  write(stored: StoredSession): void {
    try {
      globalThis.sessionStorage?.setItem(KEY, JSON.stringify(stored));
    } catch {
      // Armazenamento indisponível: a sessão vive só em memória.
    }
  },
  clear(): void {
    try {
      globalThis.sessionStorage?.removeItem(KEY);
    } catch {
      // Nada a limpar.
    }
  },
};
