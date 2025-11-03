// Vue App Entry Point

// Initialize Vue
const app = new Vue({
  el: '#vue-app',
  router,
  store,
  template: '<router-view></router-view>'
});

// Initialize Vue Router
const router = new VueRouter({
  mode: 'hash',
  routes: [
    { path: '/', component: HomePage },
    { path: '/code-lab', component: CodeLab },
    { path: '/knowledge-cards', component: KnowledgeCards },
    { path: '/reading-tracker', component: ReadingTracker }
  ]
});

// Initialize Vuex Store
const store = new Vuex.Store({
  state: {
    articles: [],
    codeSnippets: [],
    knowledgeCards: [],
    readingHistory: [],
    userPreferences: {}
  },
  mutations: {
    setArticles(state, articles) {
      state.articles = articles;
    },
    setCodeSnippets(state, codeSnippets) {
      state.codeSnippets = codeSnippets;
    },
    setKnowledgeCards(state, knowledgeCards) {
      state.knowledgeCards = knowledgeCards;
    },
    setUserPreferences(state, preferences) {
      state.userPreferences = preferences;
    },
    setReadingHistory(state, readingHistory) {
      state.readingHistory = readingHistory;
    },
    addReadingHistory(state, historyItem) {
      state.readingHistory.push(historyItem);
    }
  },
  actions: {
    fetchArticles({ commit }) {
      return axios.get('/vue/api/articles')
        .then(response => {
          commit('setArticles', response.data);
        })
        .catch(error => {
          console.error('Error fetching articles:', error);
        });
    },
    fetchCodeSnippets({ commit }) {
      return axios.get('/vue/api/code-snippets')
        .then(response => {
          commit('setCodeSnippets', response.data);
        })
        .catch(error => {
          console.error('Error fetching code snippets:', error);
        });
    },
    fetchKnowledgeCards({ commit }) {
      return axios.get('/vue/api/knowledge-cards')
        .then(response => {
          commit('setKnowledgeCards', response.data);
        })
        .catch(error => {
          console.error('Error fetching knowledge cards:', error);
        });
    },
    fetchUserPreferences({ commit }) {
      return axios.get('/vue/api/user-preferences')
        .then(response => {
          commit('setUserPreferences', response.data);
        })
        .catch(error => {
          console.error('Error fetching user preferences:', error);
        });
    },
    fetchReadingHistory({ commit }) {
      return axios.get('/vue/api/reading-history')
        .then(response => {
          commit('setReadingHistory', response.data);
        })
        .catch(error => {
          console.error('Error fetching reading history:', error);
        });
    },
    saveReadingHistory({ commit }, historyItem) {
      return axios.post('/vue/api/save-reading-history', historyItem)
        .then(response => {
          commit('addReadingHistory', response.data);
        })
        .catch(error => {
          console.error('Error saving reading history:', error);
        });
    },
    saveReadingProgress({ commit }, progressItem) {
      // This is a mock implementation - in real app, we'd save to API
      console.log('Saving reading progress:', progressItem);
    }
  }
});

// Initialize Vue App
const app = new Vue({
  el: '#vue-app',
  router,
  store,
  mounted() {
    // Fetch initial data
    this.$store.dispatch('fetchArticles');
    this.$store.dispatch('fetchCodeSnippets');
    this.$store.dispatch('fetchKnowledgeCards');
    this.$store.dispatch('fetchUserPreferences');
    this.$store.dispatch('fetchReadingHistory');
  }
});

// Home Page Component
const HomePage = Vue.component('HomePage', {
  template: `
    <div>
      <h1>Java Blog Aggregator</h1>
      <div class="row">
        <div class="col-md-8">
          <h2>Latest Articles</h2>
          <div v-for="article in articles" :key="article.id" class="article-preview">
            <h3><a :href="'/article/' + article.id">{{ article.title }}</a></h3>
            <p>{{ article.content.substring(0, 100) }}...</p>
          </div>
        </div>
        <div class="col-md-4">
          <h2>Knowledge Cards</h2>
          <div v-for="card in knowledgeCards" :key="card.id" class="card">
            <div class="card-body">
              <h5 class="card-title">{{ card.title }}</h5>
              <p class="card-text">{{ card.content.substring(0, 80) }}...</p>
              <a :href="'/knowledge-card/' + card.id" class="btn btn-primary">Learn More</a>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  computed: {
    articles() {
      return this.$store.state.articles;
    },
    knowledgeCards() {
      return this.$store.state.knowledgeCards;
    }
  },
  mounted() {
    this.$store.dispatch('fetchArticles');
    this.$store.dispatch('fetchKnowledgeCards');
  }
});

// Code Lab Component
const CodeLab = Vue.component('CodeLab', {
  template: `
    <div>
      <h1>Interactive Code Lab</h1>
      <div class="row">
        <div class="col-md-6">
          <div class="form-group">
            <label for="codeInput">Java Code:</label>
            <textarea id="codeInput" v-model="code" class="form-control" rows="15"></textarea>
          </div>
          <button @click="runCode" class="btn btn-primary">Run Code</button>
        </div>
        <div class="col-md-6">
          <div class="result-container">
            <h3>Output:</h3>
            <pre id="output">{{ output }}</pre>
          </div>
          <div class="error-container" v-if="error">
            <h3>Error:</h3>
            <pre id="error">{{ error }}</pre>
          </div>
        </div>
      </div>
    </div>
  `,
  data() {
    return {
      code: 'public class HelloWorld {\n  public static void main(String[] args) {\n    System.out.println("Hello World!");\n  }\n}',
      output: '',
      error: ''
    };
  },
  methods: {
    runCode() {
      axios.post('/vue/api/run-code', { code: this.code })
        .then(response => {
          this.output = response.data.output;
          this.error = response.data.error;
        })
        .catch(error => {
          console.error('Error running code:', error);
          this.error = 'An error occurred while running the code.';
        });
    }
  }
});

// Knowledge Cards Component
const KnowledgeCards = Vue.component('KnowledgeCards', {
  template: `
    <div>
      <h1>Knowledge Cards</h1>
      <div class="row">
        <div v-for="card in knowledgeCards" :key="card.id" class="col-md-4 mb-4">
          <div class="card">
            <div class="card-body">
              <h5 class="card-title">{{ card.title }}</h5>
              <p class="card-text">{{ card.content }}</p>
              <span class="badge badge-primary">{{ card.category }}</span>
              <div class="card-actions mt-3">
                <button @click="toggleFavorite(card.id)" class="btn btn-sm btn-outline-primary">
                  <i :class="['fa', favoriteCards.includes(card.id) ? 'fa-heart' : 'fa-heart-o']"></i>
                  {{ favoriteCards.includes(card.id) ? 'Unfavorite' : 'Favorite' }}
                </button>
                <button @click="shareCard(card.id)" class="btn btn-sm btn-outline-secondary">
                  <i class="fa fa-share-alt"></i> Share
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  data() {
    return {
      favoriteCards: []
    };
  },
  computed: {
    knowledgeCards() {
      return this.$store.state.knowledgeCards;
    }
  },
  mounted() {
    this.$store.dispatch('fetchKnowledgeCards');
    // Load favorites from local storage
    this.favoriteCards = JSON.parse(localStorage.getItem('favoriteCards') || '[]');
  },
  methods: {
    toggleFavorite(cardId) {
      if (this.favoriteCards.includes(cardId)) {
        this.favoriteCards = this.favoriteCards.filter(id => id !== cardId);
      } else {
        this.favoriteCards.push(cardId);
      }
      localStorage.setItem('favoriteCards', JSON.stringify(this.favoriteCards));
    },
    shareCard(cardId) {
      const card = this.knowledgeCards.find(c => c.id === cardId);
      if (card) {
        const shareText = `${card.title}: ${card.content}`;
        if (navigator.share) {
          navigator.share({ text: shareText });
        } else {
          alert('Share not supported in this browser.');
        }
      }
    }
  }
});

// Reading Tracker Component
const ReadingTracker = Vue.component('ReadingTracker', {
  template: `
    <div>
      <h1>Reading Tracker</h1>
      <div class="row">
        <div class="col-md-6">
          <h2>Reading History</h2>
          <table class="table table-striped">
            <thead>
              <tr>
                <th>Article</th>
                <th>Date</th>
                <th>Duration</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in readingHistory" :key="item.id">
                <td>{{ item.articleTitle }}</td>
                <td>{{ new Date(item.date).toLocaleDateString() }}</td>
                <td>{{ item.duration }} seconds</td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="col-md-6">
          <h2>Reading Heatmap</h2>
          <div id="heatmap" class="heatmap-container">
            <!-- Heatmap will be rendered here -->
          </div>
        </div>
      </div>
    </div>
  `,
  computed: {
    readingHistory() {
      return this.$store.state.readingHistory;
    }
  },
  mounted() {
    this.$store.dispatch('fetchReadingHistory');
    this.renderHeatmap();
  },
  methods: {
    renderHeatmap() {
      // This is a mock implementation - in real app, we'd use a heatmap library
      const heatmapContainer = document.getElementById('heatmap');
      heatmapContainer.innerHTML = '<p>Heatmap visualization would be rendered here using actual data.</p>';
    }
  }
});

// Custom Vue Directives

// Directive for code highlighting
Vue.directive('highlight', {
  inserted: function(el) {
    Prism.highlightElement(el);
  }
});

// Directive for mind map rendering
Vue.directive('mindmap', {
  inserted: function(el) {
    mermaid.initialize({ startOnLoad: true });
    mermaid.render('mindmap', el.textContent, function(svgCode) {
      el.innerHTML = svgCode;
    });
  }
});

// Directive for tooltip with term definition
Vue.directive('term', {
  inserted: function(el, binding) {
    el.setAttribute('title', binding.value.definition);
    el.classList.add('term');
    
    // Add custom tooltip styling
    const style = document.createElement('style');
    style.textContent = '.term { cursor: help; border-bottom: 1px dotted #007bff; }'; 
    document.head.appendChild(style);
  }
});

// Global Components

// Code Block Component
Vue.component('code-block', {
  template: `
    <div class="code-block">
      <div class="code-header">
        <h4>{{ title }}</h4>
        <div class="code-actions">
          <button @click="toggleCollapse" class="btn btn-sm btn-outline-secondary">
            <i :class="['fa', collapsed ? 'fa-expand' : 'fa-compress']"></i>
            {{ collapsed ? 'Expand' : 'Collapse' }}
          </button>
          <button @click="copyCode" class="btn btn-sm btn-outline-secondary">
            <i class="fa fa-copy"></i> Copy
          </button>
          <button @click="runCode" class="btn btn-sm btn-outline-primary" v-if="runnable">
            <i class="fa fa-play"></i> Run
          </button>
        </div>
      </div>
      <div v-if="!collapsed" class="code-content">
        <pre><code :class="'language-' + language" v-highlight>{{ code }}</code></pre>
      </div>
      <div v-if="output" class="code-output">
        <h5>Output:</h5>
        <pre>{{ output }}</pre>
      </div>
    </div>
  `,
  props: ['code', 'language', 'title', 'runnable'],
  data() {
    return {
      collapsed: false,
      output: ''
    };
  },
  methods: {
    toggleCollapse() {
      this.collapsed = !this.collapsed;
    },
    copyCode() {
      navigator.clipboard.writeText(this.code).then(() => {
        alert('Code copied to clipboard!');
      }).catch(err => {
        console.error('Could not copy code: ', err);
      });
    },
    runCode() {
      // This is a mock implementation - in real app, we'd send code to backend for execution
      this.output = 'Code executed successfully! (Mock implementation)';
    }
  }
});

// Knowledge Card Component
Vue.component('knowledge-card', {
  template: `
    <div class="card knowledge-card">
      <div class="card-body">
        <h5 class="card-title">{{ card.title }}</h5>
        <p class="card-text">{{ card.content }}</p>
        <span class="badge badge-primary">{{ card.category }}</span>
        <div class="card-actions mt-3">
          <button @click="toggleFavorite" class="btn btn-sm btn-outline-primary">
            <i :class="['fa', isFavorite ? 'fa-heart' : 'fa-heart-o']"></i>
            {{ isFavorite ? 'Unfavorite' : 'Favorite' }}
          </button>
          <button @click="shareCard" class="btn btn-sm btn-outline-secondary">
            <i class="fa fa-share-alt"></i> Share
          </button>
        </div>
      </div>
    </div>
  `,
  props: ['card'],
  data() {
    return {
      isFavorite: false
    };
  },
  mounted() {
    // Check if this card is in favorites
    const favoriteCards = JSON.parse(localStorage.getItem('favoriteCards') || '[]');
    this.isFavorite = favoriteCards.includes(this.card.id);
  },
  methods: {
    toggleFavorite() {
      this.isFavorite = !this.isFavorite;
      let favoriteCards = JSON.parse(localStorage.getItem('favoriteCards') || '[]');
      
      if (this.isFavorite) {
        favoriteCards.push(this.card.id);
      } else {
        favoriteCards = favoriteCards.filter(id => id !== this.card.id);
      }
      
      localStorage.setItem('favoriteCards', JSON.stringify(favoriteCards));
    },
    shareCard() {
      const shareText = `${this.card.title}: ${this.card.content}`;
      if (navigator.share) {
        navigator.share({ text: shareText });
      } else {
        alert('Share not supported in this browser.');
      }
    }
  }
});

// Article Mind Map Component
Vue.component('article-mindmap', {
  template: `
    <div class="article-mindmap">
      <h3>Article Structure</h3>
      <div v-mindmap>
        graph TD
        A[{{ article.title }}]
        <template v-for="(section, index) in sections" :key="index">
          B{{ index }}[{{ section.title }}]
          A --> B{{ index }}
          <template v-for="(subsection, subIndex) in section.subsections" :key="subIndex">
            C{{ index }}{{ subIndex }}[{{ subsection.title }}]
            B{{ index }} --> C{{ index }}{{ subIndex }}
          </template>
        </template>
      </div>
    </div>
  `,
  props: ['article'],
  computed: {
    sections() {
      // Extract sections from article content
      // This is a mock implementation - in real app, we'd parse the actual content
      return [
        { title: 'Introduction', subsections: [] },
        { 
          title: 'Main Content', 
          subsections: [
            { title: 'Section 1' },
            { title: 'Section 2' }
          ] 
        },
        { title: 'Conclusion', subsections: [] }
      ];
    }
  }
});

// Reading Progress Tracker Component
Vue.component('reading-progress', {
  template: `
    <div class="reading-progress">
      <div class="progress-bar" :style="{ width: progress + '%' }"></div>
      <div class="progress-text">{{ progress }}% read</div>
    </div>
  `,
  props: ['articleId'],
  data() {
    return {
      progress: 0
    };
  },
  mounted() {
    // Track reading progress
    window.addEventListener('scroll', this.updateProgress);
    this.updateProgress();
  },
  beforeDestroy() {
    window.removeEventListener('scroll', this.updateProgress);
  },
  methods: {
    updateProgress() {
      const articleElement = document.getElementById(`article-${this.articleId}`);
      if (articleElement) {
        const rect = articleElement.getBoundingClientRect();
        const scrollTop = window.scrollY || document.documentElement.scrollTop;
        const offsetTop = rect.top + scrollTop;
        const articleHeight = rect.height;
        const viewportHeight = window.innerHeight;
        
        if (scrollTop + viewportHeight < offsetTop) {
          this.progress = 0;
        } else if (scrollTop > offsetTop + articleHeight) {
          this.progress = 100;
        } else {
          const visibleHeight = viewportHeight - (offsetTop - scrollTop);
          this.progress = Math.min(100, Math.max(0, (visibleHeight / articleHeight) * 100));
        }
        
        // Save progress to store
        this.$store.dispatch('saveReadingProgress', {
          articleId: this.articleId,
          progress: this.progress
        });
      }
    }
  }
});
