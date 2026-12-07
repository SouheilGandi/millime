class ServiceProvider {
  late String? code;
  late String? abreviation;
  late String? label;



ServiceProvider({
    this.code, 
    this.abreviation, 
    this.label  
  });

  factory ServiceProvider.fromJson(Map<String, dynamic> json) {
    return ServiceProvider(
      code: json['code'], //1
      abreviation: json['abreviation'], //1
      label: json['label'], 

    );
  }
}

	
