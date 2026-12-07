import 'dart:async';
import 'package:flutter/material.dart';
import 'package:millime/features/transactions/cashout_otp/cashout_otp_model.dart';

class OtpProvider extends ChangeNotifier {
  Timer? _timer;
  late OtpModel _currentOtp;
  int _remainingSeconds = 10;
  bool _isExpired = false;

  OtpModel get currentOtp => _currentOtp;
  int get remainingSeconds => _remainingSeconds;
  bool get isExpired => _isExpired;

  void initializeWithModel(OtpModel model) {
    _currentOtp = model;
    _remainingSeconds =
        model.otpExpireDelaiCommun * 60; //    model.remainingSeconds;
    _isExpired = model.status == OtpStatus.expired || _remainingSeconds <= 0;
    print(
      'OTP initialized. Remaining seconds: $_remainingSeconds, Expired: $_isExpired',
    );

    if (!_isExpired) {
      startTimer();
    }
    notifyListeners();
  }

  void startTimer() {
    _timer?.cancel();
    _timer = Timer.periodic(const Duration(seconds: 1), (timer) {
      if (_remainingSeconds > 0) {
        _remainingSeconds--;
        notifyListeners();
      } else {
        _isExpired = true;
        _timer?.cancel();
        notifyListeners();
      }
    });
  }

  String get formattedTime {
    int minutes = _remainingSeconds ~/ 60;
    int seconds = _remainingSeconds % 60;
    return "${minutes} mn ${seconds.toString().padLeft(2, '0')} sec";
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }
}
