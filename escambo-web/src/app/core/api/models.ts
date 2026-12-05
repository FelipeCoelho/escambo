export type Role = 'MEMBER' | 'ADMIN';
export type OfferType = 'SERVICO' | 'PRODUTO';
export type TradeStatus = 'RESERVADA' | 'CONCLUIDA' | 'CANCELADA' | 'EM_DISPUTA';
export type TradeRole = 'COMPRADOR' | 'VENDEDOR';
export type DisputeDecision = 'FAVOR_VENDEDOR' | 'FAVOR_COMPRADOR';

export interface Me {
  id: string;
  email: string;
  name: string;
  phone: string | null;
  neighborhood: string;
  skills: string[];
  role: Role;
}

export interface Session {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  member: Me;
}

export interface RegisterRequest {
  email: string;
  password: string;
  name: string;
  phone: string | null;
  neighborhood: string;
  skills: string[];
}

export interface ProfileRequest {
  name: string;
  phone: string | null;
  neighborhood: string;
  skills: string[];
}

export interface PublicProfile {
  id: string;
  name: string;
  neighborhood: string;
  skills: string[];
  averageRating: number;
  reviewCount: number;
}

export interface Category {
  code: string;
  name: string;
  icon: string;
}

export interface EconomyRules {
  currency: string;
  baseCreditLimit: number;
  trustedCreditLimit: number;
  tradesToTrust: number;
  goodRating: number;
  suggestedHourlyReference: number;
  autoConfirmDays: number;
}

export interface Seller {
  id: string;
  name: string;
  averageRating: number;
  reviewCount: number;
}

export interface Offer {
  id: string;
  type: OfferType;
  title: string;
  description: string;
  categoryCode: string;
  price: number;
  photoUrl: string | null;
  neighborhood: string;
  active: boolean;
  seller: Seller;
  createdAt: string;
}

export interface OfferRequest {
  type: OfferType;
  title: string;
  description: string;
  categoryCode: string;
  price: number;
  photoUrl: string | null;
  active: boolean;
}

export interface Page<T> {
  items: T[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}

export interface Wallet {
  balance: number;
  reserved: number;
  available: number;
  creditLimit: number;
  floor: number;
  atLimit: boolean;
}

export interface StatementEntry {
  id: string;
  tradeId: string;
  amount: number;
  description: string;
  createdAt: string;
}

export interface Review {
  authorId: string;
  authorName: string;
  rating: number;
  comment: string;
  createdAt: string;
}

export interface Trade {
  id: string;
  offerId: string;
  offerTitle: string;
  price: number;
  status: TradeStatus;
  myRole: TradeRole;
  counterpartId: string;
  counterpartName: string;
  createdAt: string;
  deliveredAt: string | null;
  autoConfirmAt: string | null;
  buyerRequestedCancel: boolean;
  sellerRequestedCancel: boolean;
  disputeReason: string | null;
  closedAt: string | null;
  reviewPending: boolean;
  reviews: Review[];
}

export interface ChatMessage {
  id: string;
  senderId: string;
  senderName: string;
  mine: boolean;
  text: string;
  sentAt: string;
}

export interface LedgerHealth {
  totalSum: number;
  entries: number;
  members: number;
  openDisputes: number;
  balanced: boolean;
}

export interface Dispute {
  tradeId: string;
  offerTitle: string;
  price: number;
  buyerName: string;
  sellerName: string;
  reason: string;
  status: TradeStatus;
  createdAt: string;
}

export interface ApiErrorBody {
  status: number;
  message: string;
  fields: { field: string; message: string }[];
}
