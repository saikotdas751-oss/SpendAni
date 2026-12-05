(function () {
  var REPO = 'saikotdas751-oss/SpendAni';
  var T = {
    en: {
      nav_features: 'Features', nav_install: 'How to install', nav_faq: 'FAQ',
      eyebrow: 'Free Android app', hero_title: 'Smart Money.', hero_title2: 'Better Life.',
      hero_lead: 'Track every taka you earn and spend, stay inside your monthly budget, and see where your money goes — in English or বাংলা.',
      download: 'Download APK', how: 'How to install', meta_default: 'Android 7.0 or newer · Free',
      m_balance: 'Total balance', m_income: 'Income', m_expense: 'Expense', m_budget: 'Monthly budget · 46% used',
      f_title: 'Everything you need to manage money',
      f1_t: 'Clear dashboard', f1_d: 'Balance, income and expenses at a glance, with your top spending categories.',
      f2_t: 'Income & expenses', f2_d: 'Add, edit and delete transactions with categories, dates and notes.',
      f3_t: 'Monthly budgets', f3_d: 'Set a total budget and category limits, and watch your progress bars.',
      f4_t: 'Search & filter', f4_d: 'Find any transaction by note or category, or filter by income and expense.',
      f5_t: 'English & বাংলা', f5_d: 'Switch language any time. Amounts show in BDT (৳) with Bengali digits.',
      f6_t: 'Offline + cloud sync', f6_d: 'Works without internet and syncs to your own private account when online.',
      i_title: 'Install in 4 steps',
      i1_t: 'Download', i1_d: 'Tap “Download APK” on this page using your Android phone.',
      i2_t: 'Open the file', i2_d: 'When the download finishes, tap the file SpendAni.apk (or find it in Downloads).',
      i3_t: 'Allow installation', i3_d: 'If asked, allow your browser or Files app to install apps from this source, then tap Install.',
      i4_t: 'Create your account', i4_d: 'Open SpendAni, sign up with your email and password, and add your first transaction.',
      q_title: 'Questions',
      q1: 'Why does Android warn me before installing?', a1: 'SpendAni is installed directly from this website instead of the Play Store, so Android shows a standard warning for apps from outside the store. This is a test (debug) build.',
      q2: 'Is my data private?', a2: 'Your transactions are stored under your own account and the database rules only allow you to read and write your own data.',
      q3: 'Does it work offline?', a3: 'Yes. You can add and view transactions without internet; changes sync automatically when you are back online.',
      q4: 'Is it free?', a4: 'Yes, SpendAni is free to download and use.',
      q5: 'Which Android versions are supported?', a5: 'Android 7.0 (API 24) and newer.',
      end_title: 'Track. Save. Grow.', tagline: 'Smart Money. Better Life.', all_versions: 'All versions',
      version_fmt: function (v, mb, d) { return 'Version ' + v + ' · ' + mb + ' MB · ' + d + ' · Android 7.0+'; }
    },
    bn: {
      nav_features: 'ফিচার', nav_install: 'ইনস্টল করুন', nav_faq: 'প্রশ্নোত্তর',
      eyebrow: 'ফ্রি অ্যান্ড্রয়েড অ্যাপ', hero_title: 'স্মার্ট অর্থ।', hero_title2: 'উন্নত জীবন।',
      hero_lead: 'আপনার প্রতিটি আয় ও খরচের হিসাব রাখুন, মাসিক বাজেটের মধ্যে থাকুন এবং দেখুন টাকা কোথায় যাচ্ছে — ইংরেজি বা বাংলায়।',
      download: 'APK ডাউনলোড', how: 'ইনস্টল করার নিয়ম', meta_default: 'অ্যান্ড্রয়েড ৭.০ বা নতুন · ফ্রি',
      m_balance: 'মোট ব্যালেন্স', m_income: 'আয়', m_expense: 'ব্যয়', m_budget: 'মাসিক বাজেট · ৪৬% ব্যবহৃত',
      f_title: 'টাকার হিসাব রাখার সবকিছু এক জায়গায়',
      f1_t: 'পরিষ্কার ড্যাশবোর্ড', f1_d: 'ব্যালেন্স, আয় ও ব্যয় এক নজরে, সাথে সবচেয়ে বেশি খরচের খাত।',
      f2_t: 'আয় ও ব্যয়', f2_d: 'খাত, তারিখ ও নোট সহ লেনদেন যোগ, সম্পাদনা ও মুছুন।',
      f3_t: 'মাসিক বাজেট', f3_d: 'মোট বাজেট ও খাত অনুযায়ী সীমা ঠিক করুন এবং প্রগ্রেস বারে অগ্রগতি দেখুন।',
      f4_t: 'সার্চ ও ফিল্টার', f4_d: 'নোট বা খাত দিয়ে লেনদেন খুঁজুন, অথবা আয়-ব্যয় অনুযায়ী ফিল্টার করুন।',
      f5_t: 'English ও বাংলা', f5_d: 'যেকোনো সময় ভাষা বদলান। পরিমাণ দেখায় টাকায় (৳), বাংলা সংখ্যায়।',
      f6_t: 'অফলাইন + ক্লাউড সিঙ্ক', f6_d: 'ইন্টারনেট ছাড়াই চলে এবং অনলাইনে এলে আপনার নিজস্ব অ্যাকাউন্টে সিঙ্ক হয়।',
      i_title: '৪ ধাপে ইনস্টল করুন',
      i1_t: 'ডাউনলোড', i1_d: 'আপনার অ্যান্ড্রয়েড ফোনে এই পেজের “APK ডাউনলোড” বাটন চাপুন।',
      i2_t: 'ফাইলটি খুলুন', i2_d: 'ডাউনলোড শেষ হলে SpendAni.apk ফাইলে চাপুন (অথবা Downloads ফোল্ডারে খুঁজুন)।',
      i3_t: 'ইনস্টলের অনুমতি দিন', i3_d: 'চাইলে আপনার ব্রাউজার বা Files অ্যাপকে এই উৎস থেকে অ্যাপ ইনস্টলের অনুমতি দিন, তারপর Install চাপুন।',
      i4_t: 'অ্যাকাউন্ট খুলুন', i4_d: 'SpendAni খুলে ইমেইল ও পাসওয়ার্ড দিয়ে সাইন আপ করুন এবং প্রথম লেনদেন যোগ করুন।',
      q_title: 'প্রশ্নোত্তর',
      q1: 'ইনস্টলের আগে অ্যান্ড্রয়েড সতর্কবার্তা দেখায় কেন?', a1: 'SpendAni প্লে স্টোর থেকে নয়, সরাসরি এই ওয়েবসাইট থেকে ইনস্টল হয়, তাই স্টোরের বাইরের অ্যাপের জন্য অ্যান্ড্রয়েড সাধারণ সতর্কবার্তা দেখায়। এটি একটি টেস্ট (ডিবাগ) বিল্ড।',
      q2: 'আমার তথ্য কি গোপন থাকে?', a2: 'আপনার লেনদেন আপনার নিজের অ্যাকাউন্টের অধীনে জমা থাকে এবং ডাটাবেসের নিয়ম অনুযায়ী শুধু আপনিই নিজের তথ্য দেখতে ও বদলাতে পারেন।',
      q3: 'অফলাইনে কি কাজ করে?', a3: 'হ্যাঁ। ইন্টারনেট ছাড়াও লেনদেন যোগ ও দেখা যায়; অনলাইনে ফিরলে পরিবর্তন নিজে থেকেই সিঙ্ক হয়।',
      q4: 'এটি কি ফ্রি?', a4: 'হ্যাঁ, SpendAni ডাউনলোড ও ব্যবহার ফ্রি।',
      q5: 'কোন অ্যান্ড্রয়েড ভার্সনে চলে?', a5: 'অ্যান্ড্রয়েড ৭.০ (API 24) এবং তার নতুন ভার্সনে।',
      end_title: 'হিসাব রাখুন। সঞ্চয় করুন। এগিয়ে যান।', tagline: 'স্মার্ট অর্থ। উন্নত জীবন।', all_versions: 'সব ভার্সন',
      version_fmt: function (v, mb, d) { return 'ভার্সন ' + v + ' · ' + mb + ' MB · ' + d + ' · অ্যান্ড্রয়েড ৭.০+'; }
    }
  };

  var lang = 'en';
  var release = null;

  function detect() {
    try { var s = localStorage.getItem('spendani-lang'); if (s === 'en' || s === 'bn') return s; } catch (e) {}
    return (navigator.language || '').toLowerCase().indexOf('bn') === 0 ? 'bn' : 'en';
  }

  function render() {
    var dict = T[lang];
    document.documentElement.lang = lang;
    document.querySelectorAll('[data-i18n]').forEach(function (el) {
      var k = el.getAttribute('data-i18n');
      if (typeof dict[k] === 'string') el.textContent = dict[k];
    });
    document.querySelectorAll('.lang button').forEach(function (b) {
      b.setAttribute('aria-pressed', b.getAttribute('data-lang') === lang ? 'true' : 'false');
    });
    var meta = document.getElementById('meta');
    if (release) {
      var d = new Date(release.date).toLocaleDateString(lang === 'bn' ? 'bn-BD' : 'en-GB', { year: 'numeric', month: 'short', day: 'numeric' });
      var mb = (release.size / 1048576).toLocaleString(lang === 'bn' ? 'bn-BD' : 'en-US', { maximumFractionDigits: 1 });
      var v = release.version.replace(/^v/, '');
      meta.textContent = dict.version_fmt(lang === 'bn' ? Number(v.split('.')[0]).toLocaleString('bn-BD') + v.slice(v.indexOf('.')).replace(/\d/g, function (n) { return Number(n).toLocaleString('bn-BD'); }) : v, mb, d);
    } else {
      meta.textContent = dict.meta_default;
    }
    document.title = 'SpendAni — ' + dict.tagline;
  }

  document.querySelectorAll('.lang button').forEach(function (b) {
    b.addEventListener('click', function () {
      lang = b.getAttribute('data-lang');
      try { localStorage.setItem('spendani-lang', lang); } catch (e) {}
      render();
    });
  });

  document.getElementById('year').textContent = new Date().getFullYear();
  lang = detect();
  render();

  // Show the real latest version/size from GitHub when available; the download link works without it.
  fetch('https://api.github.com/repos/' + REPO + '/releases/latest', { headers: { Accept: 'application/vnd.github+json' } })
    .then(function (r) { return r.ok ? r.json() : Promise.reject(); })
    .then(function (j) {
      var apk = (j.assets || []).filter(function (a) { return /\.apk$/i.test(a.name); })[0];
      if (!apk) return;
      release = { version: j.tag_name, size: apk.size, date: j.published_at };
      render();
    })
    .catch(function () {});
})();
