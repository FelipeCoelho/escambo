/// Modelos imutáveis espelhando os contratos da API Escambo `/api/v1`.
library;

double _number(Object? value) => (value as num? ?? 0).toDouble();

List<Map<String, Object?>> _list(Object? value) =>
    (value as List<Object?>? ?? const []).cast<Map<String, Object?>>();

class Member {
  const Member({required this.id, required this.name, required this.neighborhood, required this.skills, required this.isAdmin});

  factory Member.fromJson(Map<String, Object?> json) => Member(
        id: json['id'] as String,
        name: json['name'] as String,
        neighborhood: json['neighborhood'] as String? ?? '',
        skills: (json['skills'] as List<Object?>? ?? const []).cast<String>(),
        isAdmin: json['role'] == 'ADMIN',
      );

  final String id;
  final String name;
  final String neighborhood;
  final List<String> skills;
  final bool isAdmin;
}

class Session {
  const Session({required this.accessToken, required this.expiresAt, required this.member});

  factory Session.fromJson(Map<String, Object?> json, DateTime now) => Session(
        accessToken: json['accessToken'] as String,
        expiresAt: now.add(Duration(seconds: (json['expiresIn'] as num).toInt())),
        member: Member.fromJson(json['member'] as Map<String, Object?>),
      );

  final String accessToken;
  final DateTime expiresAt;
  final Member member;

  bool isValidAt(DateTime instant) => expiresAt.isAfter(instant);
}

class Category {
  const Category({required this.code, required this.name});

  factory Category.fromJson(Map<String, Object?> json) =>
      Category(code: json['code'] as String, name: json['name'] as String);

  final String code;
  final String name;
}

class Seller {
  const Seller({required this.id, required this.name, required this.averageRating, required this.reviewCount});

  factory Seller.fromJson(Map<String, Object?> json) => Seller(
        id: json['id'] as String,
        name: json['name'] as String,
        averageRating: _number(json['averageRating']),
        reviewCount: (json['reviewCount'] as num? ?? 0).toInt(),
      );

  final String id;
  final String name;
  final double averageRating;
  final int reviewCount;
}

class Offer {
  const Offer({
    required this.id,
    required this.isService,
    required this.title,
    required this.description,
    required this.categoryCode,
    required this.price,
    required this.neighborhood,
    required this.seller,
  });

  factory Offer.fromJson(Map<String, Object?> json) => Offer(
        id: json['id'] as String,
        isService: json['type'] == 'SERVICO',
        title: json['title'] as String,
        description: json['description'] as String? ?? '',
        categoryCode: json['categoryCode'] as String,
        price: _number(json['price']),
        neighborhood: json['neighborhood'] as String? ?? '',
        seller: Seller.fromJson(json['seller'] as Map<String, Object?>),
      );

  final String id;
  final bool isService;
  final String title;
  final String description;
  final String categoryCode;
  final double price;
  final String neighborhood;
  final Seller seller;
}

class Wallet {
  const Wallet({
    required this.balance,
    required this.reserved,
    required this.available,
    required this.creditLimit,
    required this.floor,
    required this.atLimit,
  });

  factory Wallet.fromJson(Map<String, Object?> json) => Wallet(
        balance: _number(json['balance']),
        reserved: _number(json['reserved']),
        available: _number(json['available']),
        creditLimit: _number(json['creditLimit']),
        floor: _number(json['floor']),
        atLimit: json['atLimit'] as bool? ?? false,
      );

  final double balance;
  final double reserved;
  final double available;
  final double creditLimit;
  final double floor;
  final bool atLimit;

  /// Simula a compra como o backend valida (RN06): disponível − preço ≥ piso.
  bool canAfford(double price) => (available - price) >= floor - 0.000001;
}

class StatementEntry {
  const StatementEntry({required this.id, required this.tradeId, required this.amount, required this.description, required this.createdAt});

  factory StatementEntry.fromJson(Map<String, Object?> json) => StatementEntry(
        id: json['id'] as String,
        tradeId: json['tradeId'] as String,
        amount: _number(json['amount']),
        description: json['description'] as String? ?? '',
        createdAt: DateTime.parse(json['createdAt'] as String),
      );

  final String id;
  final String tradeId;
  final double amount;
  final String description;
  final DateTime createdAt;
}

enum TradeStatus {
  reservada('RESERVADA', 'CU reservados'),
  concluida('CONCLUIDA', 'Concluída'),
  cancelada('CANCELADA', 'Cancelada'),
  emDisputa('EM_DISPUTA', 'Em disputa');

  const TradeStatus(this.apiName, this.label);

  final String apiName;
  final String label;

  static TradeStatus fromApi(String value) =>
      values.firstWhere((status) => status.apiName == value, orElse: () => TradeStatus.reservada);
}

class Trade {
  const Trade({
    required this.id,
    required this.offerTitle,
    required this.price,
    required this.status,
    required this.iAmBuyer,
    required this.counterpartName,
    required this.createdAt,
    required this.deliveredAt,
    required this.autoConfirmAt,
    required this.buyerRequestedCancel,
    required this.sellerRequestedCancel,
    required this.reviewPending,
  });

  factory Trade.fromJson(Map<String, Object?> json) => Trade(
        id: json['id'] as String,
        offerTitle: json['offerTitle'] as String,
        price: _number(json['price']),
        status: TradeStatus.fromApi(json['status'] as String),
        iAmBuyer: json['myRole'] == 'COMPRADOR',
        counterpartName: json['counterpartName'] as String? ?? '',
        createdAt: DateTime.parse(json['createdAt'] as String),
        deliveredAt: _date(json['deliveredAt']),
        autoConfirmAt: _date(json['autoConfirmAt']),
        buyerRequestedCancel: json['buyerRequestedCancel'] as bool? ?? false,
        sellerRequestedCancel: json['sellerRequestedCancel'] as bool? ?? false,
        reviewPending: json['reviewPending'] as bool? ?? false,
      );

  final String id;
  final String offerTitle;
  final double price;
  final TradeStatus status;
  final bool iAmBuyer;
  final String counterpartName;
  final DateTime createdAt;
  final DateTime? deliveredAt;
  final DateTime? autoConfirmAt;
  final bool buyerRequestedCancel;
  final bool sellerRequestedCancel;
  final bool reviewPending;

  /// Espelha as transições do backend (que continua sendo a fonte da regra).
  bool get canDeliver => !iAmBuyer && status == TradeStatus.reservada && deliveredAt == null;

  bool get canConfirm => iAmBuyer && status == TradeStatus.reservada;

  bool get canRequestCancel =>
      status == TradeStatus.reservada && !(iAmBuyer ? buyerRequestedCancel : sellerRequestedCancel);

  bool get canDispute => status == TradeStatus.reservada;

  static DateTime? _date(Object? value) => value is String ? DateTime.parse(value) : null;
}

class ChatMessage {
  const ChatMessage({required this.id, required this.mine, required this.senderName, required this.text, required this.sentAt});

  factory ChatMessage.fromJson(Map<String, Object?> json) => ChatMessage(
        id: json['id'] as String,
        mine: json['mine'] as bool? ?? false,
        senderName: json['senderName'] as String? ?? '',
        text: json['text'] as String,
        sentAt: DateTime.parse(json['sentAt'] as String),
      );

  final String id;
  final bool mine;
  final String senderName;
  final String text;
  final DateTime sentAt;
}

List<T> parseItems<T>(Object? page, T Function(Map<String, Object?>) parse) =>
    _list((page! as Map<String, Object?>)['items']).map(parse).toList();

List<T> parseList<T>(Object? list, T Function(Map<String, Object?>) parse) => _list(list).map(parse).toList();
