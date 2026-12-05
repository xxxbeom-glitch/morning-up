package com.lumian.morningup

/**
 * 이르나 홈(MainActivity)이 지금 화면에 보이는지(onStart~onStop). 울림 화면이 뜰 때 이 값을 기억해 두었다가,
 * 끈 뒤 홈에서 울렸으면 홈으로, 다른 앱을 쓰다 울렸으면 쓰던 앱으로 돌아가요(12-05 사용자 결정, ISS-185).
 * 새 화면이 뜨면 앞 화면의 onStop은 새 화면이 보인 뒤에 불려서, 울림 화면 onCreate 때 홈은 아직 '보임'이에요.
 */
object HomeVisibility {
    @Volatile
    var visible: Boolean = false
        private set

    fun started() {
        visible = true
    }

    fun stopped() {
        visible = false
    }
}
