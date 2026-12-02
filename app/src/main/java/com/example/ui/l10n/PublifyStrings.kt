package com.example.ui.l10n

data class PublifyStrings(
    val appName: String,
    val tagline: String,
    val signInTitle: String,
    val signInSubtitle: String,
    val signInGoogleButton: String,
    val navDashboard: String,
    val navPublish: String,
    val navProjects: String,
    val navAnalytics: String,
    val navMore: String,
    val welcomeBack: String,
    val activeWorkspace: String,
    val switchWorkspace: String,
    val createWorkspace: String,
    val createPost: String,
    val composerTitle: String,
    val aiAssistantTitle: String,
    val inboxTitle: String,
    val campaignsTitle: String,
    val teamTitle: String,
    val billingTitle: String,
    val settingsTitle: String,
    val superAdminTitle: String,
    val socialChannelsTitle: String,
    val reportsTitle: String,
    val automationsTitle: String,
    val notificationsTitle: String,
    val readOnlyInboxNotice: String,
    val emptyPostsTip: String,
    val emptyTasksTip: String,
    val retryLabel: String,
    val saveLabel: String,
    val cancelLabel: String,
    val signOutLabel: String
)

data class SupportedLanguage(
    val code: String,
    val nativeName: String
)

object PublifyL10n {
    val supportedLanguages = listOf(
        SupportedLanguage("en", "English"),
        SupportedLanguage("id", "Bahasa Indonesia"),
        SupportedLanguage("es", "Español"),
        SupportedLanguage("pt", "Português"),
        SupportedLanguage("fr", "Français"),
        SupportedLanguage("de", "Deutsch"),
        SupportedLanguage("ja", "日本語"),
        SupportedLanguage("ko", "한국어"),
        SupportedLanguage("zh", "中文")
    )

    fun strings(code: String): PublifyStrings = when (code) {
        "id" -> PublifyStrings(
            appName = "Publify",
            tagline = "SATU PLATFORM. SETIAP KANAL. KENDALI PENUH.",
            signInTitle = "Masuk ke Publify",
            signInSubtitle = "Kelola publikasi, analitik, proyek tim, kampanye, dan AI dari satu workspace terintegrasi.",
            signInGoogleButton = "Masuk dengan Google",
            navDashboard = "Beranda",
            navPublish = "Publikasi",
            navProjects = "Proyek",
            navAnalytics = "Analitik",
            navMore = "Lainnya",
            welcomeBack = "Selamat datang kembali",
            activeWorkspace = "Workspace Aktif",
            switchWorkspace = "Ganti Workspace",
            createWorkspace = "Buat Workspace",
            createPost = "Buat Konten",
            composerTitle = "Composer & Jadwal",
            aiAssistantTitle = "Asisten AI",
            inboxTitle = "Kotak Masuk (Read-Only)",
            campaignsTitle = "Kampanye",
            teamTitle = "Tim & Brand",
            billingTitle = "Langganan & PAYG",
            settingsTitle = "Pengaturan & Tema",
            superAdminTitle = "Super Admin",
            socialChannelsTitle = "Kanal Sosial Media",
            reportsTitle = "Laporan & Ekspor",
            automationsTitle = "Otomasi Alur Kerja",
            notificationsTitle = "Notifikasi",
            readOnlyInboxNotice = "Mode baca-saja aktif sesuai kebijakan produk. Balasan DM/komentar tidak tersedia.",
            emptyPostsTip = "Belum ada konten. Buat draf atau jadwalkan posting lintas platform pertama Anda.",
            emptyTasksTip = "Belum ada tugas pada proyek ini. Tambahkan tugas baru untuk mulai berkolaborasi.",
            retryLabel = "Coba Lagi",
            saveLabel = "Simpan",
            cancelLabel = "Batal",
            signOutLabel = "Keluar"
        )
        "es" -> baseStrings("Iniciar sesión con Google", "Inicio", "Publicar", "Proyectos", "Analítica", "Más", "Asistente AI", "Bandeja (Solo lectura)", "Campañas", "Equipo y Marcas", "Suscripción", "Ajustes", "Cerrar sesión")
        "pt" -> baseStrings("Entrar com Google", "Início", "Publicar", "Projetos", "Análises", "Mais", "Assistente IA", "Caixa (Somente leitura)", "Campanhas", "Equipe e Marcas", "Assinatura", "Configurações", "Sair")
        "fr" -> baseStrings("Se connecter avec Google", "Accueil", "Publier", "Projets", "Analytique", "Plus", "Assistant IA", "Boîte (Lecture seule)", "Campagnes", "Équipe & Marques", "Abonnement", "Paramètres", "Déconnexion")
        "de" -> baseStrings("Mit Google anmelden", "Dashboard", "Beiträge", "Projekte", "Analysen", "Mehr", "KI-Assistent", "Posteingang (Nur Lesen)", "Kampagnen", "Team & Marken", "Abo & Abrechnung", "Einstellungen", "Abmelden")
        "ja" -> baseStrings("Google でログイン", "ホーム", "投稿", "プロジェクト", "分析", "その他", "AI アシスタント", "受信箱 (閲覧専用)", "キャンペーン", "チーム", "プラン", "設定", "ログアウト")
        "ko" -> baseStrings("Google로 로그인", "홈", "게시", "프로젝트", "분석", "더보기", "AI 어시스턴트", "수신함 (읽기 전용)", "캠페인", "팀 및 브랜드", "구독", "설정", "로그아웃")
        "zh" -> baseStrings("使用 Google 登录", "概览", "发布", "项目", "分析", "更多", "AI 助手", "收件箱 (只读)", "营销活动", "团队与品牌", "订阅", "设置", "退出登录")
        else -> PublifyStrings(
            appName = "Publify",
            tagline = "ONE PLATFORM. EVERY CHANNEL. COMPLETE CONTROL.",
            signInTitle = "Sign in to Publify",
            signInSubtitle = "Centralize cross-channel publishing, analytics, projects, campaigns, and AI workflows in one workspace.",
            signInGoogleButton = "Sign in with Google",
            navDashboard = "Home",
            navPublish = "Publish",
            navProjects = "Projects",
            navAnalytics = "Analytics",
            navMore = "More",
            welcomeBack = "Welcome back",
            activeWorkspace = "Active Workspace",
            switchWorkspace = "Switch Workspace",
            createWorkspace = "Create Workspace",
            createPost = "Create Post",
            composerTitle = "Composer & Calendar",
            aiAssistantTitle = "AI Assistant",
            inboxTitle = "Unified Inbox (Read-Only)",
            campaignsTitle = "Campaigns",
            teamTitle = "Team & Brands",
            billingTitle = "Billing & PAYG",
            settingsTitle = "Settings & Themes",
            superAdminTitle = "Super Admin",
            socialChannelsTitle = "Social Channels",
            reportsTitle = "Reports & Exports",
            automationsTitle = "Workflow Automations",
            notificationsTitle = "Notifications",
            readOnlyInboxNotice = "Unified Inbox is strictly read-only per product policy. Replying to DMs or comments is disabled.",
            emptyPostsTip = "No posts yet. Create a draft or schedule your first multi-platform post.",
            emptyTasksTip = "No tasks yet. Add a task to start tracking deliverables.",
            retryLabel = "Retry",
            saveLabel = "Save",
            cancelLabel = "Cancel",
            signOutLabel = "Sign out"
        )
    }

    private fun baseStrings(
        signInBtn: String,
        navDash: String,
        navPub: String,
        navProj: String,
        navAna: String,
        navMore: String,
        aiTitle: String,
        inboxTitle: String,
        campaignsTitle: String,
        teamTitle: String,
        billingTitle: String,
        settingsTitle: String,
        signOut: String
    ) = strings("en").copy(
        signInGoogleButton = signInBtn,
        navDashboard = navDash,
        navPublish = navPub,
        navProjects = navProj,
        navAnalytics = navAna,
        navMore = navMore,
        aiAssistantTitle = aiTitle,
        inboxTitle = inboxTitle,
        campaignsTitle = campaignsTitle,
        teamTitle = teamTitle,
        billingTitle = billingTitle,
        settingsTitle = settingsTitle,
        signOutLabel = signOut
    )
}
