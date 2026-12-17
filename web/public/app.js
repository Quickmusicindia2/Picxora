const STRINGS = {
  en: {
    appName: 'Picxora',
    tagline: 'Share moments in your own language',
    login: 'Log In',
    register: 'Create Account',
    usernameOrEmail: 'Username or Email',
    username: 'Username',
    fullName: 'Full Name',
    email: 'Email',
    password: 'Password',
    demoBtn: 'Try Demo Account (aarav)',
    home: 'Home',
    explore: 'Explore',
    post: 'Post',
    profile: 'Profile',
    followingFeed: 'Following',
    discoverFeed: 'For You',
    emptyFeedTitle: 'Your feed is quiet',
    emptyFeedSub: 'Follow creators or browse For You to explore community posts.',
    browseAll: 'Browse For You',
    likes: (n) => (n === 1 ? '1 like' : `${n} likes`),
    viewComments: (n) => (n === 1 ? 'View 1 comment' : `View all ${n} comments`),
    comments: 'Comments',
    addComment: 'Write a comment...',
    send: 'Post',
    noComments: 'No comments yet. Be the first!',
    searchPlaceholder: 'Search users or posts...',
    people: 'People',
    explorePosts: 'Explore',
    follow: 'Follow',
    following: 'Following',
    followers: 'Followers',
    posts: 'Posts',
    saved: 'Saved',
    editProfile: 'Edit Profile',
    logout: 'Log Out',
    createPost: 'New Post',
    pickPhoto: 'Tap to choose a photo',
    captionHint: 'Write a caption...',
    locationHint: 'Add location (optional)',
    sharePost: 'Share Post',
    save: 'Save',
    cancel: 'Cancel',
    bio: 'Bio',
    changeAvatar: 'Change Avatar Photo',
    delete: 'Delete',
    noPosts: 'No posts yet',
    noSaved: 'No saved posts yet',
    justNow: 'Just now',
    mAgo: (m) => `${m}m ago`,
    hAgo: (h) => `${h}h ago`,
    dAgo: (d) => `${d}d ago`,
    yourStory: 'Your Story',
    addStory: 'Add to Story',
    storyCaptionHint: 'Add a caption (optional)',
    shareStory: 'Share Story',
    settings: 'Settings',
    messages: 'Messages',
    messageBtn: 'Message',
    typeMessage: 'Message...',
    noChats: 'No messages yet',
    startChat: 'Search someone below to start a chat.',
    newChat: 'Start New Chat',
    languageLabel: 'App Language',
    termsTitle: 'Terms of Service',
    termsBody: 'Welcome to Picxora. By creating an account or sharing photos, stories, comments, or messages, you agree to respect community guidelines, post only content you own or have permission to share, keep your account secure, and avoid harassment or spam.',
    privacyTitle: 'Privacy Policy',
    privacyBody: 'Your privacy matters at Picxora. We collect only your profile details, uploaded media, and social interactions to power your feed, stories, and chat. Passwords are salted and hashed with scrypt, and we never sell your personal data.',
    appVersion: 'App Version',
  },
  hi: {
    appName: 'पिक्सोरा',
    tagline: 'अपनी भाषा में हर पल साझा करें',
    login: 'लॉग इन करें',
    register: 'नया खाता बनाएं',
    usernameOrEmail: 'यूज़रनेम या ईमेल',
    username: 'यूज़रनेम',
    fullName: 'पूरा नाम',
    email: 'ईमेल',
    password: 'पासवर्ड',
    demoBtn: 'डेमो अकाउंट से देखें (aarav)',
    home: 'होम',
    explore: 'खोजें',
    post: 'पोस्ट',
    profile: 'प्रोफ़ाइल',
    followingFeed: 'फ़ॉलोइंग',
    discoverFeed: 'सभी पोस्ट',
    emptyFeedTitle: 'अभी आपका फ़ीड खाली है',
    emptyFeedSub: 'लोगों को फ़ॉलो करें या समुदाय की पोस्ट देखने के लिए सभी पोस्ट चुनें।',
    browseAll: 'सभी पोस्ट देखें',
    likes: (n) => `${n} पसंद`,
    viewComments: (n) => `सभी ${n} टिप्पणियाँ देखें`,
    comments: 'टिप्पणियाँ',
    addComment: 'अपनी टिप्पणी लिखें...',
    send: 'भेजें',
    noComments: 'अभी कोई टिप्पणी नहीं है। पहली टिप्पणी करें!',
    searchPlaceholder: 'लोग या पोस्ट खोजें...',
    people: 'लोग',
    explorePosts: 'लोकप्रिय पोस्ट',
    follow: 'फ़ॉलो करें',
    following: 'फ़ॉलो किया',
    followers: 'फ़ॉलोअर्स',
    posts: 'पोस्ट',
    saved: 'सहेजे गए',
    editProfile: 'प्रोफ़ाइल बदलें',
    logout: 'लॉग आउट',
    createPost: 'नई पोस्ट',
    pickPhoto: 'फ़ोटो चुनने के लिए टैप करें',
    captionHint: 'कैप्शन लिखें...',
    locationHint: 'स्थान जोड़ें (वैकल्पिक)',
    sharePost: 'पोस्ट साझा करें',
    save: 'सहेजें',
    cancel: 'रद्द करें',
    bio: 'परिचय (Bio)',
    changeAvatar: 'प्रोफ़ाइल फ़ोटो बदलें',
    delete: 'हटाएं',
    noPosts: 'अभी कोई पोस्ट नहीं',
    noSaved: 'अभी कोई सहेजी गई पोस्ट नहीं',
    justNow: 'अभी',
    mAgo: (m) => `${m} मिनट पहले`,
    hAgo: (h) => `${h} घंटे पहले`,
    dAgo: (d) => `${d} दिन पहले`,
    yourStory: 'आपकी स्टोरी',
    addStory: 'नई स्टोरी जोड़ें',
    storyCaptionHint: 'कैप्शन लिखें (वैकल्पिक)',
    shareStory: 'स्टोरी साझा करें',
    settings: 'सेटिंग्स',
    messages: 'संदेश (Chat)',
    messageBtn: 'संदेश',
    typeMessage: 'संदेश लिखें...',
    noChats: 'अभी कोई बातचीत नहीं',
    startChat: 'बातचीत शुरू करने के लिए नीचे किसी को खोजें।',
    newChat: 'नई बातचीत शुरू करें',
    languageLabel: 'ऐप की भाषा',
    termsTitle: 'सेवा की शर्तें (Terms of Service)',
    termsBody: 'पिक्सोरा (Picxora) में आपका स्वागत है। खाता बनाने या फ़ोटो, स्टोरी, टिप्पणी या संदेश साझा करने पर आप सामुदायिक सम्मान बनाए रखने, केवल अपनी या अनुमति-प्राप्त सामग्री पोस्ट करने और स्पैम व उत्पीड़न से दूर रहने से सहमत होते हैं।',
    privacyTitle: 'गोपनीयता नीति (Privacy Policy)',
    privacyBody: 'पिक्सोरा में आपकी गोपनीयता सर्वोपरि है। हम केवल आपका फ़ीड, स्टोरी और चैट चलाने के लिए प्रोफ़ाइल व अपलोड की गई सामग्री सहेजते हैं। पासवर्ड scrypt से सुरक्षित रहते हैं और हम आपका निजी डेटा किसी को नहीं बेचते।',
    appVersion: 'ऐप वर्ज़न',
  },
  hinglish: {
    appName: 'Picxora',
    tagline: 'Apni bhasha me har moment share karein',
    login: 'Log In',
    register: 'Naya Account Banayein',
    usernameOrEmail: 'Username ya Email',
    username: 'Username',
    fullName: 'Poora Naam',
    email: 'Email',
    password: 'Password',
    demoBtn: 'Demo Account Try Karein (aarav)',
    home: 'Home',
    explore: 'Explore',
    post: 'Post',
    profile: 'Profile',
    followingFeed: 'Following',
    discoverFeed: 'Sabke Posts',
    emptyFeedTitle: 'Aapka feed abhi khaali hai',
    emptyFeedSub: 'Creators ko follow karein ya Sabke Posts kholein.',
    browseAll: 'Sabke Posts Dekhein',
    likes: (n) => (n === 1 ? '1 like' : `${n} likes`),
    viewComments: (n) => `Sabhi ${n} comments dekhein`,
    comments: 'Comments',
    addComment: 'Comment likhein...',
    send: 'Bhejein',
    noComments: 'Abhi koi comment nahi hai. Pehla comment karein!',
    searchPlaceholder: 'Users ya posts search karein...',
    people: 'Log',
    explorePosts: 'Explore',
    follow: 'Follow',
    following: 'Following',
    followers: 'Followers',
    posts: 'Posts',
    saved: 'Saved',
    editProfile: 'Profile Edit Karein',
    logout: 'Log Out',
    createPost: 'Naya Post',
    pickPhoto: 'Photo choose karne ke liye tap karein',
    captionHint: 'Caption likhein...',
    locationHint: 'Location daalein (optional)',
    sharePost: 'Post Share Karein',
    save: 'Save Karein',
    cancel: 'Cancel',
    bio: 'Bio',
    changeAvatar: 'Profile Photo Badlein',
    delete: 'Delete',
    noPosts: 'Abhi koi post nahi hai',
    noSaved: 'Abhi koi saved post nahi hai',
    justNow: 'Abhi',
    mAgo: (m) => `${m}m pehle`,
    hAgo: (h) => `${h}h pehle`,
    dAgo: (d) => `${d}d pehle`,
    yourStory: 'Aapki Story',
    addStory: 'Story Lagayein',
    storyCaptionHint: 'Caption likhein (optional)',
    shareStory: 'Story Share Karein',
    settings: 'Settings',
    messages: 'Messages',
    messageBtn: 'Message',
    typeMessage: 'Message likhein...',
    noChats: 'Abhi koi chat nahi hai',
    startChat: 'Chat shuru karne ke liye neeche search karein.',
    newChat: 'Naya Chat Shuru Karein',
    languageLabel: 'App Language',
    termsTitle: 'Terms of Service',
    termsBody: 'Picxora me aapka swagat hai. Account banane ya photos, stories, comments aur messages share karne par aap community rules follow karne, sirf apna ya permitted content post karne, aur spam/harassment se door rehne se agree karte hain.',
    privacyTitle: 'Privacy Policy',
    privacyBody: 'Picxora me aapki privacy sabse important hai. Hum sirf aapka feed, stories aur chat chalane ke liye profile aur uploaded media store karte hain. Passwords scrypt se hashed rehte hain aur hum aapka personal data kisi ko nahi bechte.',
    appVersion: 'App Version',
  },
};

const state = {
  token: localStorage.getItem('picxora_token') || '',
  user: JSON.parse(localStorage.getItem('picxora_user') || 'null'),
  lang: localStorage.getItem('picxora_lang') || 'hinglish',
  authMode: 'login',
  authError: '',
  tab: 'feed',
  feedScope: 'following',
  posts: [],
  storyGroups: [],
  activeStoryViewer: null,
  storyDraftFile: null,
  storyDraftUrl: '',
  exploreQuery: '',
  exploreUsers: [],
  explorePosts: [],
  profileUsername: null,
  profileData: null,
  profileTab: 'posts',
  savedPosts: [],
  commentsModal: null,
  connectionsModal: null,
  previewPost: null,
  editProfileOpen: false,
  settingsOpen: false,
  legalModal: null,
  chatConversations: [],
  chatSearch: '',
  chatUsers: [],
  chatPartner: null,
  chatMessages: [],
  draftImageFile: null,
  draftImageUrl: '',
  busy: false,
};

function t() {
  return STRINGS[state.lang] || STRINGS.en;
}

function escapeHtml(str = '') {
  return String(str)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}

function relativeTime(iso) {
  if (!iso) return '';
  const diff = Math.max(0, Date.now() - new Date(iso).getTime());
  const mins = Math.floor(diff / 60000);
  const hrs = Math.floor(diff / 3600000);
  const days = Math.floor(diff / 86400000);
  const s = t();
  if (mins < 1) return s.justNow;
  if (mins < 60) return s.mAgo(mins);
  if (hrs < 24) return s.hAgo(hrs);
  return s.dAgo(days);
}

function showToast(msg) {
  const el = document.getElementById('toast');
  el.textContent = msg;
  el.classList.remove('hidden');
  clearTimeout(showToast._timer);
  showToast._timer = setTimeout(() => el.classList.add('hidden'), 2400);
}

async function api(path, options = {}) {
  const headers = { ...(options.headers || {}) };
  if (state.token) headers.Authorization = `Bearer ${state.token}`;
  if (options.json !== undefined) {
    headers['Content-Type'] = 'application/json';
    options.body = JSON.stringify(options.json);
  }
  const res = await fetch(path, { ...options, headers });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    if (res.status === 401 && state.token) {
      logout();
    }
    throw new Error(data.error || 'Request failed');
  }
  return data;
}

function saveAuth(token, user) {
  state.token = token;
  state.user = user;
  localStorage.setItem('picxora_token', token);
  localStorage.setItem('picxora_user', JSON.stringify(user));
}

function logout() {
  state.token = '';
  state.user = null;
  localStorage.removeItem('picxora_token');
  localStorage.removeItem('picxora_user');
  render();
}

const SVG_PATHS = {
  home: '<path d="M3 10.5L12 3l9 7.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z" />',
  homeFilled: '<path fill="currentColor" stroke="none" d="M12 2.2 2.5 10a1 1 0 0 0-.5.85V20a2 2 0 0 0 2 2h5.5v-6.5a1.5 1.5 0 0 1 1.5-1.5h2a1.5 1.5 0 0 1 1.5 1.5V22H20a2 2 0 0 0 2-2v-9.15a1 1 0 0 0-.5-.85L12 2.2Z" />',
  search: '<circle cx="11" cy="11" r="7" /><path d="m20 20-3.5-3.5" />',
  plusBox: '<rect x="3" y="3" width="18" height="18" rx="4" /><path d="M12 8v8M8 12h8" />',
  plus: '<path d="M12 5v14M5 12h14" />',
  user: '<circle cx="12" cy="8" r="4" /><path d="M4 20c0-3.6 3.6-6 8-6s8 2.4 8 6" />',
  userFilled: '<circle cx="12" cy="8" r="4.5" fill="currentColor" stroke="none" /><path fill="currentColor" stroke="none" d="M4 20.5C4 16.6 7.6 14 12 14s8 2.6 8 6.5a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1Z" />',
  heart: '<path d="M12 20.5s-7.5-4.7-9.2-9.2C1.7 8.4 3.6 5 7 5c2 0 3.7 1.1 5 2.8C13.3 6.1 15 5 17 5c3.4 0 5.3 3.4 4.2 6.3-1.7 4.5-9.2 9.2-9.2 9.2z" />',
  heartFilled: '<path fill="currentColor" stroke="none" d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" />',
  comment: '<path d="M21 11.5a8.5 8.5 0 0 1-12.3 7.6L3 21l1.9-5.7A8.5 8.5 0 1 1 21 11.5z" />',
  bookmark: '<path d="M6 3h12a1 1 0 0 1 1 1v17l-7-4-7 4V4a1 1 0 0 1 1-1z" />',
  bookmarkFilled: '<path fill="currentColor" stroke="none" d="M6 2a2 2 0 0 0-2 2v18l8-4.5L20 22V4a2 2 0 0 0-2-2H6z" />',
  send: '<path d="M22 2 11 13" /><path d="m22 2-7 20-4-9-9-4Z" />',
  settings: '<circle cx="12" cy="12" r="3" /><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9c.26.6.85 1 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z" />',
  refresh: '<path d="M21 12a9 9 0 1 1-2.64-6.36" /><path d="M21 3v6h-6" />',
  close: '<path d="M18 6 6 18M6 6l12 12" />',
  back: '<path d="M19 12H5M12 19l-7-7 7-7" />',
  camera: '<path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z" /><circle cx="12" cy="13" r="4" />',
  trash: '<path d="M3 6h18M8 6V4h8v2M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6" />',
  doc: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" /><path d="M14 2v6h6M8 13h8M8 17h5" />',
  lock: '<rect x="3" y="11" width="18" height="11" rx="2" /><path d="M7 11V7a5 5 0 0 1 10 0v4" />',
};

function svgIcon(name, size = 21) {
  const path = SVG_PATHS[name] || '';
  return `<svg width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${path}</svg>`;
}

function renderAvatar(avatarUrl, name, size = 38, ring = false) {
  const initial = escapeHtml((name || 'U').trim().charAt(0).toUpperCase());
  const inner = avatarUrl
    ? `<img class="avatar" src="${escapeHtml(avatarUrl)}" alt="${initial}" style="width:${size}px;height:${size}px" />`
    : `<div class="avatar" style="width:${size}px;height:${size}px;font-size:${Math.round(size * 0.4)}px">${initial}</div>`;
  return ring ? `<span class="avatar-ring">${inner}</span>` : inner;
}

function renderTopbar(extraRight = '') {
  const s = t();
  return `
    <header class="topbar">
      <div class="brand-row">
        <img class="brand-logo" src="/assets/picxora-logo.svg" alt="Picxora" />
        <span class="brand-title">${escapeHtml(s.appName)}</span>
      </div>
      <div style="display:flex;align-items:center;gap:8px">
        <select class="lang-select" id="langSelect">
          <option value="en" ${state.lang === 'en' ? 'selected' : ''}>English</option>
          <option value="hi" ${state.lang === 'hi' ? 'selected' : ''}>हिन्दी</option>
          <option value="hinglish" ${state.lang === 'hinglish' ? 'selected' : ''}>Hinglish</option>
        </select>
        ${extraRight}
      </div>
    </header>
  `;
}

function renderAuth() {
  const s = t();
  const isReg = state.authMode === 'register';
  return `
    ${renderTopbar()}
    <div class="auth-wrap">
      <div class="auth-hero">
        <img src="/assets/picxora-logo.svg" alt="Picxora" />
        <div class="brand-title" style="font-size:32px">${escapeHtml(s.appName)}</div>
        <p>${escapeHtml(s.tagline)}</p>
      </div>
      <div class="tabs">
        <button class="tab-btn ${!isReg ? 'active' : ''}" data-auth-mode="login">${escapeHtml(s.login)}</button>
        <button class="tab-btn ${isReg ? 'active' : ''}" data-auth-mode="register">${escapeHtml(s.register)}</button>
      </div>
      <form id="authForm" style="display:flex;flex-direction:column;gap:10px">
        ${isReg ? `
          <input class="input" name="username" placeholder="${escapeHtml(s.username)}" required />
          <input class="input" name="fullName" placeholder="${escapeHtml(s.fullName)}" required />
          <input class="input" name="email" type="email" placeholder="${escapeHtml(s.email)}" required />
        ` : `
          <input class="input" name="identifier" placeholder="${escapeHtml(s.usernameOrEmail)}" required />
        `}
        <input class="input" name="password" type="password" placeholder="${escapeHtml(s.password)}" required />
        ${state.authError ? `<div class="error-text">${escapeHtml(state.authError)}</div>` : ''}
        <button class="btn btn-primary" type="submit" ${state.busy ? 'disabled' : ''}>
          ${escapeHtml(isReg ? s.register : s.login)}
        </button>
      </form>
      ${!isReg ? `<button class="btn btn-outline" id="demoLoginBtn">${escapeHtml(s.demoBtn)}</button>` : ''}
    </div>
  `;
}

function renderPostCard(post) {
  const s = t();
  const isOwner = state.user && post.author.id === state.user.id;
  return `
    <article class="post-card" data-post-id="${post.id}">
      <div class="post-header">
        <div class="post-author" data-open-user="${escapeHtml(post.author.username)}">
          ${renderAvatar(post.author.avatarUrl, post.author.fullName, 36, true)}
          <div>
            <div style="font-weight:700;font-size:14px">${escapeHtml(post.author.username)}</div>
            ${post.location ? `<div class="muted">${escapeHtml(post.location)}</div>` : ''}
          </div>
        </div>
        ${isOwner ? `<button class="btn btn-sm btn-danger" data-delete-post="${post.id}" title="${escapeHtml(s.delete)}">${svgIcon('trash', 15)}</button>` : ''}
      </div>
      <div class="post-image-wrap" data-dbl-like="${post.id}">
        <img src="${escapeHtml(post.imageUrl)}" alt="${escapeHtml(post.caption)}" />
      </div>
      <div class="post-actions">
        <button class="icon-btn ${post.isLiked ? 'liked' : ''}" data-like-post="${post.id}">${svgIcon(post.isLiked ? 'heartFilled' : 'heart', 22)}</button>
        <button class="icon-btn" data-open-comments="${post.id}">${svgIcon('comment', 21)}</button>
        <span class="spacer"></span>
        <button class="icon-btn" data-bookmark-post="${post.id}">${svgIcon(post.isBookmarked ? 'bookmarkFilled' : 'bookmark', 21)}</button>
      </div>
      <div class="post-meta">
        <strong>${escapeHtml(s.likes(post.likesCount))}</strong>
        ${post.caption ? `<div><strong>${escapeHtml(post.author.username)}</strong> ${escapeHtml(post.caption)}</div>` : ''}
        ${post.commentsCount > 0 ? `<div class="muted clickable" data-open-comments="${post.id}">${escapeHtml(s.viewComments(post.commentsCount))}</div>` : ''}
        <div class="muted">${escapeHtml(relativeTime(post.createdAt))}</div>
      </div>
    </article>
  `;
}

function renderStoryBar() {
  const s = t();
  const ownGroup = state.storyGroups.find((g) => g.isOwn);
  const others = state.storyGroups.filter((g) => !g.isOwn);
  const ownHasStories = ownGroup && ownGroup.stories.length > 0;

  return `
    <div class="stories-bar">
      <div class="story-item">
        <div class="story-avatar-wrap">
          <div class="${ownHasStories ? (ownGroup.hasUnseen ? 'avatar-ring' : 'story-seen-ring') : ''}" ${ownHasStories ? `data-open-story="${state.user.id}"` : 'id="addStoryTrigger"'}>
            ${renderAvatar(state.user.avatarUrl, state.user.fullName, 56)}
          </div>
          <span class="story-add-badge" id="addStoryPlus">${svgIcon('plus', 13)}</span>
        </div>
        <div class="story-name">${escapeHtml(s.yourStory)}</div>
      </div>
      ${others.map((g) => `
        <div class="story-item" data-open-story="${g.author.id}">
          <div class="${g.hasUnseen ? 'avatar-ring' : 'story-seen-ring'}">
            ${renderAvatar(g.author.avatarUrl, g.author.fullName, 56)}
          </div>
          <div class="story-name">${escapeHtml(g.author.username)}</div>
        </div>
      `).join('')}
      <input id="storyImageInput" type="file" accept="image/*" hidden />
    </div>
  `;
}

function renderFeed() {
  const s = t();
  return `
    ${renderTopbar(`
      <button class="icon-btn" id="refreshFeedBtn" title="Refresh">${svgIcon('refresh', 20)}</button>
      <button class="icon-btn" id="openChatBtn" title="${escapeHtml(s.messages)}">${svgIcon('send', 20)}</button>
    `)}
    ${renderStoryBar()}
    <div class="chips">
      <button class="chip ${state.feedScope === 'following' ? 'active' : ''}" data-feed-scope="following">${escapeHtml(s.followingFeed)}</button>
      <button class="chip ${state.feedScope === 'discover' ? 'active' : ''}" data-feed-scope="discover">${escapeHtml(s.discoverFeed)}</button>
    </div>
    ${state.posts.length === 0 ? `
      <div class="empty-box">
        <strong>${escapeHtml(s.emptyFeedTitle)}</strong>
        <div class="muted">${escapeHtml(s.emptyFeedSub)}</div>
        ${state.feedScope !== 'discover' ? `<button class="btn btn-primary" data-feed-scope="discover">${escapeHtml(s.browseAll)}</button>` : ''}
      </div>
    ` : state.posts.map(renderPostCard).join('')}
  `;
}

function renderExplore() {
  const s = t();
  return `
    ${renderTopbar()}
    <div style="padding:10px 14px">
      <input class="input" id="exploreSearch" value="${escapeHtml(state.exploreQuery)}" placeholder="${escapeHtml(s.searchPlaceholder)}" />
    </div>
    ${state.exploreUsers.length ? `
      <div style="padding:4px 14px;font-weight:700;font-size:13px">${escapeHtml(s.people)}</div>
      <div class="people-row">
        ${state.exploreUsers.map((u) => `
          <div class="person-card">
            <div class="clickable" data-open-user="${escapeHtml(u.username)}">
              ${renderAvatar(u.avatarUrl, u.fullName, 50, true)}
            </div>
            <div class="clickable" style="font-weight:700;font-size:13px" data-open-user="${escapeHtml(u.username)}">${escapeHtml(u.username)}</div>
            <div class="muted">${escapeHtml(u.fullName)}</div>
            ${state.user && u.id !== state.user.id ? `
              <button class="btn btn-sm ${u.isFollowing ? 'btn-outline' : 'btn-primary'}" data-follow-user="${u.id}">
                ${escapeHtml(u.isFollowing ? s.following : s.follow)}
              </button>
            ` : ''}
          </div>
        `).join('')}
      </div>
    ` : ''}
    <div style="padding:6px 14px;font-weight:700;font-size:13px">${escapeHtml(s.explorePosts)}</div>
    <div class="grid-3">
      ${state.explorePosts.map((p) => `
        <div class="grid-tile" data-preview-post="${p.id}">
          <img src="${escapeHtml(p.imageUrl)}" alt="${escapeHtml(p.caption)}" />
        </div>
      `).join('')}
    </div>
  `;
}

function renderCreate() {
  const s = t();
  return `
    ${renderTopbar()}
    <form id="createPostForm" style="padding:16px 14px;display:flex;flex-direction:column;gap:12px">
      <h3 style="font-size:17px">${escapeHtml(s.createPost)}</h3>
      <label class="upload-box">
        ${state.draftImageUrl
          ? `<img src="${escapeHtml(state.draftImageUrl)}" alt="Preview" />`
          : `<span style="color:var(--pink)">${svgIcon('camera', 40)}</span><span class="muted">${escapeHtml(s.pickPhoto)}</span>`}
        <input id="postImageInput" type="file" accept="image/*" hidden />
      </label>
      <textarea class="textarea" name="caption" rows="3" placeholder="${escapeHtml(s.captionHint)}"></textarea>
      <input class="input" name="location" placeholder="${escapeHtml(s.locationHint)}" />
      <button class="btn btn-primary" type="submit" ${!state.draftImageFile || state.busy ? 'disabled' : ''}>
        ${escapeHtml(s.sharePost)}
      </button>
    </form>
  `;
}

function renderProfile() {
  const s = t();
  const profile = state.profileData;
  if (!profile) {
    return `${renderTopbar()}<div class="empty-box"><div class="muted">Loading...</div></div>`;
  }
  const u = profile.user;
  const posts = state.profileTab === 'saved' && u.isOwnProfile ? state.savedPosts : profile.posts;

  return `
    ${renderTopbar(u.isOwnProfile
      ? `<button class="icon-btn" id="openChatBtn" title="${escapeHtml(s.messages)}">${svgIcon('send', 20)}</button><button class="icon-btn" id="openSettingsBtn" title="${escapeHtml(s.settings)}">${svgIcon('settings', 20)}</button>`
      : `<button class="icon-btn" id="backFromProfileBtn">${svgIcon('back', 20)}</button>`)}
    <div class="profile-header">
      <div class="profile-top">
        ${renderAvatar(u.avatarUrl, u.fullName, 74, true)}
        <div class="stats-row">
          <div><div class="stat-num">${u.postsCount}</div><div class="muted">${escapeHtml(s.posts)}</div></div>
          <div class="clickable" data-open-connections="followers"><div class="stat-num">${u.followersCount}</div><div class="muted">${escapeHtml(s.followers)}</div></div>
          <div class="clickable" data-open-connections="following"><div class="stat-num">${u.followingCount}</div><div class="muted">${escapeHtml(s.following)}</div></div>
        </div>
      </div>
      <div>
        <div style="font-weight:700">@${escapeHtml(u.username)} · ${escapeHtml(u.fullName)}</div>
        ${u.bio ? `<div style="font-size:14px;margin-top:4px">${escapeHtml(u.bio)}</div>` : ''}
      </div>
      ${u.isOwnProfile
        ? `<div style="display:flex;gap:8px">
             <button class="btn btn-outline" style="flex:1" id="openEditProfileBtn">${escapeHtml(s.editProfile)}</button>
             <button class="btn btn-outline" style="flex:1" id="openSettingsBtn2">${svgIcon('settings', 16)} ${escapeHtml(s.settings)}</button>
           </div>`
        : `<div style="display:flex;gap:8px">
             <button class="btn ${u.isFollowing ? 'btn-outline' : 'btn-primary'}" style="flex:1" id="profileFollowBtn">${escapeHtml(u.isFollowing ? s.following : s.follow)}</button>
             <button class="btn btn-outline" style="flex:1" data-open-thread="${u.id}">${escapeHtml(s.messageBtn)}</button>
           </div>`}
      ${u.isOwnProfile ? `
        <div class="tabs">
          <button class="tab-btn ${state.profileTab === 'posts' ? 'active' : ''}" data-profile-tab="posts">${escapeHtml(s.posts)}</button>
          <button class="tab-btn ${state.profileTab === 'saved' ? 'active' : ''}" data-profile-tab="saved">${escapeHtml(s.saved)}</button>
        </div>
      ` : ''}
    </div>
    ${posts.length === 0 ? `
      <div class="empty-box"><div class="muted">${escapeHtml(state.profileTab === 'saved' ? s.noSaved : s.noPosts)}</div></div>
    ` : `
      <div class="grid-3">
        ${posts.map((p) => `
          <div class="grid-tile" data-preview-post="${p.id}">
            <img src="${escapeHtml(p.imageUrl)}" alt="${escapeHtml(p.caption)}" />
          </div>
        `).join('')}
      </div>
    `}
  `;
}

function renderModals() {
  const s = t();
  if (state.commentsModal) {
    const { post, comments } = state.commentsModal;
    return `
      <div class="modal-backdrop" id="modalBackdrop">
        <div class="modal-sheet">
          <div style="display:flex;justify-content:space-between;align-items:center">
            <strong>${escapeHtml(s.comments)}</strong>
            <button class="icon-btn" id="closeModalBtn">${svgIcon('close', 20)}</button>
          </div>
          ${comments.length === 0 ? `<div class="muted">${escapeHtml(s.noComments)}</div>` : comments.map((c) => `
            <div style="display:flex;gap:10px;align-items:flex-start">
              ${renderAvatar(c.author.avatarUrl, c.author.fullName, 32)}
              <div style="flex:1">
                <div><strong>${escapeHtml(c.author.username)}</strong> <span class="muted">${escapeHtml(relativeTime(c.createdAt))}</span></div>
                <div style="font-size:14px">${escapeHtml(c.body)}</div>
              </div>
              ${(state.user.id === c.author.id || state.user.id === post.author.id)
                ? `<button class="btn btn-sm btn-danger" data-delete-comment="${c.id}">${svgIcon('trash', 14)}</button>` : ''}
            </div>
          `).join('')}
          <form id="commentForm" style="display:flex;gap:8px;margin-top:6px">
            <input class="input" name="body" placeholder="${escapeHtml(s.addComment)}" required />
            <button class="btn btn-primary" type="submit">${escapeHtml(s.send)}</button>
          </form>
        </div>
      </div>
    `;
  }
  if (state.connectionsModal) {
    const { title, users } = state.connectionsModal;
    return `
      <div class="modal-backdrop" id="modalBackdrop">
        <div class="modal-sheet">
          <div style="display:flex;justify-content:space-between;align-items:center">
            <strong>${escapeHtml(title)}</strong>
            <button class="icon-btn" id="closeModalBtn">${svgIcon('close', 20)}</button>
          </div>
          ${users.length === 0 ? `<div class="muted">—</div>` : users.map((u) => `
            <div style="display:flex;align-items:center;gap:10px" class="clickable" data-open-user="${escapeHtml(u.username)}">
              ${renderAvatar(u.avatarUrl, u.fullName, 36)}
              <div><div style="font-weight:700">${escapeHtml(u.username)}</div><div class="muted">${escapeHtml(u.fullName)}</div></div>
            </div>
          `).join('')}
        </div>
      </div>
    `;
  }
  if (state.previewPost) {
    const p = state.previewPost;
    return `
      <div class="modal-backdrop" id="modalBackdrop">
        <div class="modal-sheet">
          <div style="display:flex;justify-content:space-between;align-items:center">
            <strong class="clickable" data-open-user="${escapeHtml(p.author.username)}">@${escapeHtml(p.author.username)}</strong>
            <button class="icon-btn" id="closeModalBtn">${svgIcon('close', 20)}</button>
          </div>
          ${renderPostCard(p)}
        </div>
      </div>
    `;
  }
  if (state.editProfileOpen && state.user) {
    return `
      <div class="modal-backdrop" id="modalBackdrop">
        <div class="modal-sheet">
          <div style="display:flex;justify-content:space-between;align-items:center">
            <strong>${escapeHtml(s.editProfile)}</strong>
            <button class="icon-btn" id="closeModalBtn">${svgIcon('close', 20)}</button>
          </div>
          <form id="editProfileForm" style="display:flex;flex-direction:column;gap:10px">
            <label class="btn btn-outline" style="text-align:center">
              ${escapeHtml(s.changeAvatar)}
              <input type="file" name="avatar" accept="image/*" hidden />
            </label>
            <input class="input" name="fullName" value="${escapeHtml(state.user.fullName)}" placeholder="${escapeHtml(s.fullName)}" required />
            <textarea class="textarea" name="bio" rows="3" placeholder="${escapeHtml(s.bio)}">${escapeHtml(state.user.bio || '')}</textarea>
            <button class="btn btn-primary" type="submit">${escapeHtml(s.save)}</button>
          </form>
        </div>
      </div>
    `;
  }
  if (state.settingsOpen && state.user) {
    return `
      <div class="modal-backdrop" id="modalBackdrop">
        <div class="modal-sheet">
          <div style="display:flex;justify-content:space-between;align-items:center">
            <strong style="display:inline-flex;align-items:center;gap:6px">${svgIcon('settings', 18)} ${escapeHtml(s.settings)}</strong>
            <button class="icon-btn" id="closeModalBtn">${svgIcon('close', 20)}</button>
          </div>
          <div style="font-size:13px;color:var(--muted)">@${escapeHtml(state.user.username)} · ${escapeHtml(state.user.fullName)}</div>
          <div>
            <div style="font-size:13px;font-weight:700;margin-bottom:6px">${escapeHtml(s.languageLabel)}</div>
            <div class="chips" style="padding:0">
              <button class="chip ${state.lang === 'en' ? 'active' : ''}" data-set-lang="en">English</button>
              <button class="chip ${state.lang === 'hi' ? 'active' : ''}" data-set-lang="hi">हिन्दी</button>
              <button class="chip ${state.lang === 'hinglish' ? 'active' : ''}" data-set-lang="hinglish">Hinglish</button>
            </div>
          </div>
          <button class="btn btn-outline" id="openEditFromSettings">${svgIcon('user', 16)} ${escapeHtml(s.editProfile)}</button>
          <button class="btn btn-outline" id="openTermsBtn">${svgIcon('doc', 16)} ${escapeHtml(s.termsTitle)}</button>
          <button class="btn btn-outline" id="openPrivacyBtn">${svgIcon('lock', 16)} ${escapeHtml(s.privacyTitle)}</button>
          <div style="display:flex;justify-content:space-between;font-size:13px;color:var(--muted);padding:4px 2px">
            <span>${escapeHtml(s.appVersion)}</span>
            <strong>v1.0.0 (1)</strong>
          </div>
          <button class="btn btn-danger" id="logoutBtn">${escapeHtml(s.logout)}</button>
        </div>
      </div>
    `;
  }
  if (state.legalModal) {
    return `
      <div class="modal-backdrop" id="modalBackdrop">
        <div class="modal-sheet">
          <div style="display:flex;justify-content:space-between;align-items:center">
            <strong>${escapeHtml(state.legalModal.title)}</strong>
            <button class="icon-btn" id="closeModalBtn">${svgIcon('close', 20)}</button>
          </div>
          <p style="font-size:14px;line-height:1.55;color:var(--text)">${escapeHtml(state.legalModal.body)}</p>
          <button class="btn btn-primary" id="closeLegalBtn">${escapeHtml(s.cancel)}</button>
        </div>
      </div>
    `;
  }
  if (state.storyDraftFile) {
    return `
      <div class="modal-backdrop" id="modalBackdrop">
        <div class="modal-sheet">
          <div style="display:flex;justify-content:space-between;align-items:center">
            <strong>${escapeHtml(s.addStory)}</strong>
            <button class="icon-btn" id="closeModalBtn">${svgIcon('close', 20)}</button>
          </div>
          <img src="${escapeHtml(state.storyDraftUrl)}" style="width:100%;aspect-ratio:1/1;object-fit:cover;border-radius:12px" />
          <form id="storyUploadForm" style="display:flex;flex-direction:column;gap:10px">
            <input class="input" name="caption" placeholder="${escapeHtml(s.storyCaptionHint)}" />
            <button class="btn btn-primary" type="submit">${escapeHtml(s.shareStory)}</button>
          </form>
        </div>
      </div>
    `;
  }
  if (state.activeStoryViewer) {
    const { group, index } = state.activeStoryViewer;
    const story = group.stories[index];
    if (!story) return '';
    return `
      <div class="story-viewer-overlay" id="storyViewerOverlay">
        <div>
          <div class="story-progress-row">
            ${group.stories.map((_, i) => `<div class="story-progress-seg ${i <= index ? 'active' : ''}"></div>`).join('')}
          </div>
          <div style="display:flex;align-items:center;justify-content:space-between;padding:6px 14px">
            <div style="display:flex;align-items:center;gap:8px">
              ${renderAvatar(group.author.avatarUrl, group.author.fullName, 32)}
              <div>
                <div style="font-weight:700;font-size:13px">${escapeHtml(group.author.username)}</div>
                <div class="muted">${escapeHtml(relativeTime(story.createdAt))}</div>
              </div>
            </div>
            <div style="display:flex;gap:8px">
              ${group.isOwn ? `<button class="btn btn-sm btn-danger" data-delete-story="${story.id}">${svgIcon('trash', 15)}</button>` : ''}
              <button class="icon-btn" id="closeStoryBtn">${svgIcon('close', 20)}</button>
            </div>
          </div>
        </div>
        <div style="flex:1;display:flex;align-items:center;justify-content:center;position:relative" id="storyTapArea">
          <img src="${escapeHtml(story.imageUrl)}" style="max-width:100%;max-height:74vh;object-fit:contain" />
        </div>
        <div style="padding:14px 16px;background:rgba(0,0,0,0.6);min-height:48px;text-align:center">
          ${story.caption ? escapeHtml(story.caption) : ''}
        </div>
      </div>
    `;
  }
  return '';
}

function renderChatList() {
  const s = t();
  const existingIds = new Set(state.chatConversations.map((c) => c.partner.id));
  const others = state.chatUsers.filter((u) => u.id !== state.user.id && (!existingIds.has(u.id) || state.chatSearch));

  return `
    ${renderTopbar(`<button class="icon-btn" id="backToFeedBtn">${svgIcon('back', 20)}</button>`)}
    <div style="padding:10px 14px">
      <div style="font-weight:800;font-size:18px;margin-bottom:8px">${escapeHtml(s.messages)}</div>
      <input class="input" id="chatSearchInput" value="${escapeHtml(state.chatSearch)}" placeholder="${escapeHtml(s.searchPlaceholder)}" />
    </div>
    ${state.chatConversations.length === 0 ? `
      <div class="empty-box" style="padding:20px">
        <strong>${escapeHtml(s.noChats)}</strong>
        <div class="muted">${escapeHtml(s.startChat)}</div>
      </div>
    ` : state.chatConversations.map((c) => `
      <div class="chat-list-item" data-open-thread="${c.partner.id}">
        ${renderAvatar(c.partner.avatarUrl, c.partner.fullName, 44, c.unreadCount > 0)}
        <div style="flex:1;min-width:0">
          <div style="display:flex;justify-content:space-between">
            <strong>${escapeHtml(c.partner.username)}</strong>
            <span class="muted">${escapeHtml(relativeTime(c.lastMessageAt))}</span>
          </div>
          <div class="muted" style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${escapeHtml(c.lastMessage)}</div>
        </div>
        ${c.unreadCount > 0 ? `<span class="chat-badge">${c.unreadCount}</span>` : ''}
      </div>
    `).join('')}
    ${others.length ? `
      <div style="padding:12px 14px 4px;font-size:12px;font-weight:700;color:var(--pink)">${escapeHtml(s.newChat)}</div>
      ${others.map((u) => `
        <div class="chat-list-item" data-open-thread="${u.id}">
          ${renderAvatar(u.avatarUrl, u.fullName, 40)}
          <div style="flex:1">
            <div style="font-weight:700">${escapeHtml(u.username)}</div>
            <div class="muted">${escapeHtml(u.fullName)}</div>
          </div>
          <button class="btn btn-sm btn-outline">${escapeHtml(s.messageBtn)}</button>
        </div>
      `).join('')}
    ` : ''}
  `;
}

function renderChatThread() {
  const s = t();
  const partner = state.chatPartner;
  return `
    ${renderTopbar(`<button class="icon-btn" id="backToChatListBtn">${svgIcon('back', 20)}</button>`)}
    ${partner ? `
      <div style="padding:10px 14px;border-bottom:1px solid var(--border);display:flex;align-items:center;gap:10px" class="clickable" data-open-user="${escapeHtml(partner.username)}">
        ${renderAvatar(partner.avatarUrl, partner.fullName, 36)}
        <div><strong>${escapeHtml(partner.username)}</strong><div class="muted">${escapeHtml(partner.fullName)}</div></div>
      </div>
    ` : ''}
    <div class="chat-thread">
      ${state.chatMessages.map((m) => `
        <div class="chat-bubble-row ${m.senderId === state.user.id ? 'mine' : ''}">
          <div class="chat-bubble">${escapeHtml(m.body)}</div>
          <div class="muted" style="margin-top:2px">${escapeHtml(relativeTime(m.createdAt))}</div>
        </div>
      `).join('')}
    </div>
    <form class="chat-composer" id="sendMsgForm">
      <input class="input" name="body" placeholder="${escapeHtml(s.typeMessage)}" required />
      <button class="btn btn-primary" type="submit">${escapeHtml(s.send)}</button>
    </form>
  `;
}

function renderBottomNav() {
  const s = t();
  return `
    <nav class="bottom-nav">
      <button class="nav-item ${state.tab === 'feed' ? 'active' : ''}" data-nav="feed">${svgIcon(state.tab === 'feed' ? 'homeFilled' : 'home', 22)}<span>${escapeHtml(s.home)}</span></button>
      <button class="nav-item ${state.tab === 'explore' ? 'active' : ''}" data-nav="explore">${svgIcon('search', 22)}<span>${escapeHtml(s.explore)}</span></button>
      <button class="nav-item ${state.tab === 'create' ? 'active' : ''}" data-nav="create">${svgIcon('plusBox', 22)}<span>${escapeHtml(s.post)}</span></button>
      <button class="nav-item ${state.tab === 'profile' ? 'active' : ''}" data-nav="profile">${svgIcon(state.tab === 'profile' ? 'userFilled' : 'user', 22)}<span>${escapeHtml(s.profile)}</span></button>
    </nav>
  `;
}

function render() {
  const root = document.getElementById('app');
  if (!state.token || !state.user) {
    root.innerHTML = renderAuth();
    bindEvents();
    return;
  }

  let content = '';
  let hideBottomNav = false;
  if (state.tab === 'feed') content = renderFeed();
  else if (state.tab === 'explore') content = renderExplore();
  else if (state.tab === 'create') content = renderCreate();
  else if (state.tab === 'chatList') { content = renderChatList(); hideBottomNav = true; }
  else if (state.tab === 'chatThread') { content = renderChatThread(); hideBottomNav = true; }
  else content = renderProfile();

  root.innerHTML = content + (hideBottomNav ? '' : renderBottomNav()) + renderModals();
  bindEvents();
}

async function loadFeed() {
  const [feedData, storyData] = await Promise.all([
    api(`/api/posts/feed?scope=${encodeURIComponent(state.feedScope)}`),
    api('/api/stories').catch(() => ({ groups: [] })),
  ]);
  state.posts = feedData.posts;
  state.storyGroups = storyData.groups || [];
  render();
}

async function loadChatList() {
  const [convosRes, usersRes] = await Promise.all([
    api('/api/messages/conversations'),
    api(`/api/users/search?q=${encodeURIComponent(state.chatSearch.trim())}`),
  ]);
  state.chatConversations = convosRes.conversations;
  state.chatUsers = usersRes.users;
  render();
}

async function loadChatThread(partnerId) {
  const res = await api(`/api/messages/${partnerId}`);
  state.chatPartner = res.partner;
  state.chatMessages = res.messages;
  render();
}

async function loadExplore() {
  const q = encodeURIComponent(state.exploreQuery.trim());
  const [postsRes, usersRes] = await Promise.all([
    api(`/api/posts/explore?q=${q}`),
    api(`/api/users/search?q=${q}`),
  ]);
  state.explorePosts = postsRes.posts;
  state.exploreUsers = usersRes.users;
  render();
}

async function loadProfile(username = state.user?.username) {
  state.profileUsername = username;
  state.profileData = await api(`/api/users/${encodeURIComponent(username)}`);
  if (state.profileData.user.isOwnProfile) {
    const saved = await api('/api/posts/saved');
    state.savedPosts = saved.posts;
  }
  render();
}

function updatePostInState(updated) {
  state.posts = state.posts.map((p) => (p.id === updated.id ? updated : p));
  state.explorePosts = state.explorePosts.map((p) => (p.id === updated.id ? updated : p));
  if (state.profileData) {
    state.profileData.posts = state.profileData.posts.map((p) => (p.id === updated.id ? updated : p));
  }
  if (state.previewPost && state.previewPost.id === updated.id) {
    state.previewPost = updated;
  }
}

function bindEvents() {
  document.getElementById('langSelect')?.addEventListener('change', (e) => {
    state.lang = e.target.value;
    localStorage.setItem('picxora_lang', state.lang);
    render();
  });

  document.querySelectorAll('[data-auth-mode]').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.authMode = btn.dataset.authMode;
      state.authError = '';
      render();
    });
  });

  document.getElementById('authForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const form = new FormData(e.target);
    const payload = Object.fromEntries(form.entries());
    state.busy = true;
    state.authError = '';
    render();
    try {
      const endpoint = state.authMode === 'register' ? '/api/auth/register' : '/api/auth/login';
      if (state.authMode === 'register') payload.preferredLang = state.lang;
      const res = await api(endpoint, { method: 'POST', json: payload });
      saveAuth(res.token, res.user);
      state.busy = false;
      state.tab = 'feed';
      await loadFeed();
    } catch (err) {
      state.busy = false;
      state.authError = err.message;
      render();
    }
  });

  document.getElementById('demoLoginBtn')?.addEventListener('click', async () => {
    try {
      const res = await api('/api/auth/login', {
        method: 'POST',
        json: { identifier: 'aarav', password: 'demo1234' },
      });
      saveAuth(res.token, res.user);
      state.tab = 'feed';
      await loadFeed();
    } catch (err) {
      showToast(err.message);
    }
  });

  document.querySelectorAll('[data-nav]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      state.tab = btn.dataset.nav;
      state.commentsModal = null;
      state.connectionsModal = null;
      state.previewPost = null;
      render();
      if (state.tab === 'feed') await loadFeed();
      else if (state.tab === 'explore') await loadExplore();
      else if (state.tab === 'profile') await loadProfile(state.user.username);
    });
  });

  document.getElementById('refreshFeedBtn')?.addEventListener('click', loadFeed);

  document.querySelectorAll('[data-feed-scope]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      state.feedScope = btn.dataset.feedScope;
      await loadFeed();
    });
  });

  document.querySelectorAll('[data-like-post]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      const id = Number(btn.dataset.likePost);
      const res = await api(`/api/posts/${id}/like`, { method: 'POST' });
      const post = state.posts.find((p) => p.id === id) || state.previewPost;
      if (post) {
        updatePostInState({ ...post, isLiked: res.liked, likesCount: res.likesCount });
        render();
      }
    });
  });

  document.querySelectorAll('[data-dbl-like]').forEach((box) => {
    box.addEventListener('dblclick', async () => {
      const id = Number(box.dataset.dblLike);
      const burst = document.createElement('div');
      burst.className = 'heart-burst';
      burst.innerHTML = svgIcon('heartFilled', 84);
      burst.style.color = '#ffffff';
      box.appendChild(burst);
      const post = state.posts.find((p) => p.id === id) || state.previewPost;
      if (post && !post.isLiked) {
        const res = await api(`/api/posts/${id}/like`, { method: 'POST' });
        updatePostInState({ ...post, isLiked: res.liked, likesCount: res.likesCount });
        setTimeout(render, 500);
      }
    });
  });

  document.querySelectorAll('[data-bookmark-post]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      const id = Number(btn.dataset.bookmarkPost);
      const res = await api(`/api/posts/${id}/bookmark`, { method: 'POST' });
      const post = state.posts.find((p) => p.id === id) || state.previewPost;
      if (post) {
        updatePostInState({ ...post, isBookmarked: res.bookmarked });
        render();
      }
    });
  });

  document.querySelectorAll('[data-delete-post]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      const id = Number(btn.dataset.deletePost);
      await api(`/api/posts/${id}`, { method: 'DELETE' });
      state.posts = state.posts.filter((p) => p.id !== id);
      state.previewPost = null;
      if (state.tab === 'profile') await loadProfile(state.profileUsername);
      else render();
    });
  });

  document.querySelectorAll('[data-open-comments]').forEach((el) => {
    el.addEventListener('click', async () => {
      const id = Number(el.dataset.openComments);
      const post = state.posts.find((p) => p.id === id) || state.previewPost;
      const res = await api(`/api/posts/${id}/comments`);
      state.previewPost = null;
      state.commentsModal = { post, comments: res.comments };
      render();
    });
  });

  document.getElementById('commentForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const body = new FormData(e.target).get('body');
    const post = state.commentsModal.post;
    const res = await api(`/api/posts/${post.id}/comments`, {
      method: 'POST',
      json: { body },
    });
    state.commentsModal.comments.push(res.comment);
    updatePostInState({ ...post, commentsCount: post.commentsCount + 1 });
    state.commentsModal.post = { ...post, commentsCount: post.commentsCount + 1 };
    render();
  });

  document.querySelectorAll('[data-delete-comment]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      const cid = Number(btn.dataset.deleteComment);
      await api(`/api/comments/${cid}`, { method: 'DELETE' });
      const post = state.commentsModal.post;
      state.commentsModal.comments = state.commentsModal.comments.filter((c) => c.id !== cid);
      updatePostInState({ ...post, commentsCount: Math.max(0, post.commentsCount - 1) });
      render();
    });
  });

  document.getElementById('exploreSearch')?.addEventListener('input', (e) => {
    state.exploreQuery = e.target.value;
    clearTimeout(bindEvents._searchTimer);
    bindEvents._searchTimer = setTimeout(loadExplore, 250);
  });

  document.querySelectorAll('[data-follow-user]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      const uid = Number(btn.dataset.followUser);
      const res = await api(`/api/users/${uid}/follow`, { method: 'POST' });
      state.exploreUsers = state.exploreUsers.map((u) =>
        u.id === uid ? { ...u, isFollowing: res.following } : u
      );
      render();
    });
  });

  document.querySelectorAll('[data-open-user]').forEach((el) => {
    el.addEventListener('click', async () => {
      state.commentsModal = null;
      state.connectionsModal = null;
      state.previewPost = null;
      state.tab = 'profile';
      state.profileTab = 'posts';
      await loadProfile(el.dataset.openUser);
    });
  });

  document.querySelectorAll('[data-preview-post]').forEach((el) => {
    el.addEventListener('click', async () => {
      const id = Number(el.dataset.previewPost);
      const res = await api(`/api/posts/${id}`);
      state.previewPost = res.post;
      render();
    });
  });

  document.getElementById('postImageInput')?.addEventListener('change', (e) => {
    const file = e.target.files?.[0];
    if (file) {
      state.draftImageFile = file;
      state.draftImageUrl = URL.createObjectURL(file);
      render();
    }
  });

  document.getElementById('createPostForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    if (!state.draftImageFile) return;
    const fd = new FormData(e.target);
    fd.append('image', state.draftImageFile);
    state.busy = true;
    render();
    try {
      await api('/api/posts', { method: 'POST', body: fd });
      state.draftImageFile = null;
      state.draftImageUrl = '';
      state.busy = false;
      state.tab = 'feed';
      showToast('Post shared!');
      await loadFeed();
    } catch (err) {
      state.busy = false;
      showToast(err.message);
      render();
    }
  });

  document.getElementById('profileFollowBtn')?.addEventListener('click', async () => {
    const u = state.profileData.user;
    const res = await api(`/api/users/${u.id}/follow`, { method: 'POST' });
    state.profileData.user = { ...u, isFollowing: res.following, followersCount: res.followersCount };
    render();
  });

  document.querySelectorAll('[data-profile-tab]').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.profileTab = btn.dataset.profileTab;
      render();
    });
  });

  document.querySelectorAll('[data-open-connections]').forEach((el) => {
    el.addEventListener('click', async () => {
      const type = el.dataset.openConnections;
      const u = state.profileData.user;
      const res = await api(`/api/users/${u.id}/${type}`);
      state.connectionsModal = { title: t()[type], users: res.users };
      render();
    });
  });

  document.getElementById('openEditProfileBtn')?.addEventListener('click', () => {
    state.editProfileOpen = true;
    render();
  });

  document.getElementById('editProfileForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    fd.append('preferredLang', state.lang);
    const res = await api('/api/users/me', { method: 'PATCH', body: fd });
    saveAuth(state.token, res.user);
    state.editProfileOpen = false;
    await loadProfile(res.user.username);
  });

  document.getElementById('backFromProfileBtn')?.addEventListener('click', async () => {
    state.tab = 'feed';
    await loadFeed();
  });

  document.getElementById('logoutBtn')?.addEventListener('click', logout);

  document.getElementById('openSettingsBtn')?.addEventListener('click', () => {
    state.settingsOpen = true;
    render();
  });
  document.getElementById('openSettingsBtn2')?.addEventListener('click', () => {
    state.settingsOpen = true;
    render();
  });
  document.getElementById('openEditFromSettings')?.addEventListener('click', () => {
    state.settingsOpen = false;
    state.editProfileOpen = true;
    render();
  });
  document.getElementById('openTermsBtn')?.addEventListener('click', () => {
    const s = t();
    state.settingsOpen = false;
    state.legalModal = { title: s.termsTitle, body: s.termsBody };
    render();
  });
  document.getElementById('openPrivacyBtn')?.addEventListener('click', () => {
    const s = t();
    state.settingsOpen = false;
    state.legalModal = { title: s.privacyTitle, body: s.privacyBody };
    render();
  });
  document.getElementById('closeLegalBtn')?.addEventListener('click', () => {
    state.legalModal = null;
    state.settingsOpen = true;
    render();
  });
  document.querySelectorAll('[data-set-lang]').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.lang = btn.dataset.setLang;
      localStorage.setItem('picxora_lang', state.lang);
      render();
    });
  });

  document.getElementById('addStoryTrigger')?.addEventListener('click', () => {
    document.getElementById('storyImageInput')?.click();
  });
  document.getElementById('addStoryPlus')?.addEventListener('click', (e) => {
    e.stopPropagation();
    document.getElementById('storyImageInput')?.click();
  });
  document.getElementById('storyImageInput')?.addEventListener('change', (e) => {
    const file = e.target.files?.[0];
    if (file) {
      state.storyDraftFile = file;
      state.storyDraftUrl = URL.createObjectURL(file);
      render();
    }
  });
  document.getElementById('storyUploadForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    fd.append('image', state.storyDraftFile);
    await api('/api/stories', { method: 'POST', body: fd });
    state.storyDraftFile = null;
    state.storyDraftUrl = '';
    showToast('Story added!');
    await loadFeed();
  });

  document.querySelectorAll('[data-open-story]').forEach((el) => {
    el.addEventListener('click', async () => {
      const uid = Number(el.dataset.openStory);
      const group = state.storyGroups.find((g) => g.author.id === uid);
      if (group && group.stories.length) {
        state.activeStoryViewer = { group, index: 0 };
        render();
        await api(`/api/stories/${group.stories[0].id}/view`, { method: 'POST' }).catch(() => {});
      }
    });
  });

  document.getElementById('closeStoryBtn')?.addEventListener('click', async () => {
    state.activeStoryViewer = null;
    await loadFeed();
  });

  document.getElementById('storyTapArea')?.addEventListener('click', async (e) => {
    if (!state.activeStoryViewer) return;
    const { group, index } = state.activeStoryViewer;
    const rect = e.currentTarget.getBoundingClientRect();
    const isLeft = (e.clientX - rect.left) < rect.width * 0.35;
    if (isLeft) {
      if (index > 0) {
        state.activeStoryViewer = { group, index: index - 1 };
        render();
      }
    } else if (index < group.stories.length - 1) {
      const nextIdx = index + 1;
      state.activeStoryViewer = { group, index: nextIdx };
      render();
      await api(`/api/stories/${group.stories[nextIdx].id}/view`, { method: 'POST' }).catch(() => {});
    } else {
      state.activeStoryViewer = null;
      await loadFeed();
    }
  });

  document.querySelectorAll('[data-delete-story]').forEach((btn) => {
    btn.addEventListener('click', async () => {
      const sid = Number(btn.dataset.deleteStory);
      await api(`/api/stories/${sid}`, { method: 'DELETE' });
      state.activeStoryViewer = null;
      await loadFeed();
    });
  });

  document.getElementById('openChatBtn')?.addEventListener('click', async () => {
    state.tab = 'chatList';
    await loadChatList();
  });
  document.getElementById('backToFeedBtn')?.addEventListener('click', async () => {
    state.tab = 'feed';
    await loadFeed();
  });
  document.getElementById('backToChatListBtn')?.addEventListener('click', async () => {
    state.tab = 'chatList';
    await loadChatList();
  });
  document.getElementById('chatSearchInput')?.addEventListener('input', (e) => {
    state.chatSearch = e.target.value;
    clearTimeout(bindEvents._chatTimer);
    bindEvents._chatTimer = setTimeout(loadChatList, 250);
  });
  document.querySelectorAll('[data-open-thread]').forEach((el) => {
    el.addEventListener('click', async () => {
      const pid = Number(el.dataset.openThread);
      state.tab = 'chatThread';
      await loadChatThread(pid);
    });
  });
  document.getElementById('sendMsgForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const body = new FormData(e.target).get('body');
    const res = await api(`/api/messages/${state.chatPartner.id}`, {
      method: 'POST',
      json: { body },
    });
    state.chatMessages.push(res.message);
    render();
  });

  document.getElementById('closeModalBtn')?.addEventListener('click', () => {
    state.commentsModal = null;
    state.connectionsModal = null;
    state.previewPost = null;
    state.editProfileOpen = false;
    state.settingsOpen = false;
    state.legalModal = null;
    state.storyDraftFile = null;
    state.storyDraftUrl = '';
    render();
  });

  document.getElementById('modalBackdrop')?.addEventListener('click', (e) => {
    if (e.target.id === 'modalBackdrop') {
      state.commentsModal = null;
      state.connectionsModal = null;
      state.previewPost = null;
      state.editProfileOpen = false;
      state.settingsOpen = false;
      state.storyDraftFile = null;
      state.storyDraftUrl = '';
      render();
    }
  });
}

(async function init() {
  render();
  if (state.token && state.user) {
    try {
      await loadFeed();
    } catch {
      render();
    }
  }
})();
