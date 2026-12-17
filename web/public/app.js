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
        <img class="brand-logo" src="/assets/picxora-logo.jpg" alt="Picxora" />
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
        <img src="/assets/picxora-logo.jpg" alt="Picxora" />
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
        ${isOwner ? `<button class="btn btn-sm btn-danger" data-delete-post="${post.id}">${escapeHtml(s.delete)}</button>` : ''}
      </div>
      <div class="post-image-wrap" data-dbl-like="${post.id}">
        <img src="${escapeHtml(post.imageUrl)}" alt="${escapeHtml(post.caption)}" />
      </div>
      <div class="post-actions">
        <button class="icon-btn ${post.isLiked ? 'liked' : ''}" data-like-post="${post.id}">${post.isLiked ? '♥' : '♡'}</button>
        <button class="icon-btn" data-open-comments="${post.id}">💬</button>
        <span class="spacer"></span>
        <button class="icon-btn" data-bookmark-post="${post.id}">${post.isBookmarked ? '🔖' : '📑'}</button>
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

function renderFeed() {
  const s = t();
  return `
    ${renderTopbar(`<button class="icon-btn" id="refreshFeedBtn" title="Refresh">↻</button>`)}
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
          : `<span style="font-size:32px">📷</span><span class="muted">${escapeHtml(s.pickPhoto)}</span>`}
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
      ? `<button class="btn btn-sm btn-outline" id="logoutBtn">${escapeHtml(s.logout)}</button>`
      : `<button class="btn btn-sm btn-outline" id="backFromProfileBtn">←</button>`)}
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
        ? `<button class="btn btn-outline" id="openEditProfileBtn">${escapeHtml(s.editProfile)}</button>`
        : `<button class="btn ${u.isFollowing ? 'btn-outline' : 'btn-primary'}" id="profileFollowBtn">${escapeHtml(u.isFollowing ? s.following : s.follow)}</button>`}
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
            <button class="icon-btn" id="closeModalBtn">✕</button>
          </div>
          ${comments.length === 0 ? `<div class="muted">${escapeHtml(s.noComments)}</div>` : comments.map((c) => `
            <div style="display:flex;gap:10px;align-items:flex-start">
              ${renderAvatar(c.author.avatarUrl, c.author.fullName, 32)}
              <div style="flex:1">
                <div><strong>${escapeHtml(c.author.username)}</strong> <span class="muted">${escapeHtml(relativeTime(c.createdAt))}</span></div>
                <div style="font-size:14px">${escapeHtml(c.body)}</div>
              </div>
              ${(state.user.id === c.author.id || state.user.id === post.author.id)
                ? `<button class="btn btn-sm btn-danger" data-delete-comment="${c.id}">✕</button>` : ''}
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
            <button class="icon-btn" id="closeModalBtn">✕</button>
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
            <button class="icon-btn" id="closeModalBtn">✕</button>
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
            <button class="icon-btn" id="closeModalBtn">✕</button>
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
  return '';
}

function renderBottomNav() {
  const s = t();
  return `
    <nav class="bottom-nav">
      <button class="nav-item ${state.tab === 'feed' ? 'active' : ''}" data-nav="feed"><span>🏠</span><span>${escapeHtml(s.home)}</span></button>
      <button class="nav-item ${state.tab === 'explore' ? 'active' : ''}" data-nav="explore"><span>🔍</span><span>${escapeHtml(s.explore)}</span></button>
      <button class="nav-item ${state.tab === 'create' ? 'active' : ''}" data-nav="create"><span>➕</span><span>${escapeHtml(s.post)}</span></button>
      <button class="nav-item ${state.tab === 'profile' ? 'active' : ''}" data-nav="profile"><span>👤</span><span>${escapeHtml(s.profile)}</span></button>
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
  if (state.tab === 'feed') content = renderFeed();
  else if (state.tab === 'explore') content = renderExplore();
  else if (state.tab === 'create') content = renderCreate();
  else content = renderProfile();

  root.innerHTML = content + renderBottomNav() + renderModals();
  bindEvents();
}

async function loadFeed() {
  const data = await api(`/api/posts/feed?scope=${encodeURIComponent(state.feedScope)}`);
  state.posts = data.posts;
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
      burst.textContent = '🤍';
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

  document.getElementById('closeModalBtn')?.addEventListener('click', () => {
    state.commentsModal = null;
    state.connectionsModal = null;
    state.previewPost = null;
    state.editProfileOpen = false;
    render();
  });

  document.getElementById('modalBackdrop')?.addEventListener('click', (e) => {
    if (e.target.id === 'modalBackdrop') {
      state.commentsModal = null;
      state.connectionsModal = null;
      state.previewPost = null;
      state.editProfileOpen = false;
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
