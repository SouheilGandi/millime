class ServiceProvider {
  final String code;
  final String abreviation;

  ServiceProvider({required this.code, required this.abreviation});

  factory ServiceProvider.fromJson(Map<String, dynamic> json) {
    return ServiceProvider(
      code: json['code'] ?? '',
      abreviation: json['abreviation'] ?? '',
    );
  }

  Map<String, dynamic> toJson() {
    return {'code': code, 'abbreviation': abreviation};
  }

  static Map<String, String> transformProvidersToMap(List<ServiceProvider> providers) {
    return {
      for (var provider in providers) provider.code: provider.abreviation,
    };
  }
}
