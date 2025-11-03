var JBA = JBA || {};
JBA.aiAnalysis = {};

JBA.aiAnalysis.init = function() {
	// Initialize AI content analysis features
	JBA.aiAnalysis.setupAIDialog();
	JBA.aiAnalysis.setupInteractionDashboard();
};

// Setup AI content analysis dialog
JBA.aiAnalysis.setupAIDialog = function() {
	// Add AI analysis button to item rows
	$(document).on('mouseenter', '.item-row', function() {
		var itemId = $(this).find('.itemLink').attr('id');
		var aiButton = '<i class="fa fa-brain fa-4x socialIconAI" onclick="JBA.aiAnalysis.showAIDialog(' + itemId + ')" title="AI Content Analysis"></i>';
		$(this).find('.socialButtons').append(aiButton);
	});
	
	// Create the AI dialog
	BootstrapDialog.show({
		id: 'aiAnalysisDialog',
		title: 'AI Content Analysis',
		message: '<div id="aiAnalysisContent"><div class="text-center"><i class="fa fa-spinner fa-spin fa-5x"></i></div></div>',
		closable: true,
		size: BootstrapDialog.SIZE_WIDE,
		buttons: [
			{
				label: 'Close',
				action: function(dialog) {
					dialog.close();
				}
			}
		]
	}).close(); // Close immediately to hide it initially
};

// Show AI content analysis dialog for an item
JBA.aiAnalysis.showAIDialog = function(itemId) {
	// Open the dialog
	var dialog = $('#aiAnalysisDialog').data('bootstrap-dialog');
	if(dialog) {
		dialog.open();
	}
	
	// Load AI analysis data
	$.getJSON('/api/ai-analysis/' + itemId, function(data) {
		// Build the analysis content
		var content = '';
		
		// Technical points section
		content += '<h3>Technical Points</h3>';
		content += '<ul class="list-group">';
		$.each(data.technicalPoints, function(index, point) {
			content += '<li class="list-group-item">' + point + '</li>';
		});
		content += '</ul>';
		
		// Related articles section
		content += '<h3>Related Articles</h3>';
		if(data.relatedArticles && data.relatedArticles.length > 0) {
			content += '<div class="row">';
			$.each(data.relatedArticles, function(index, article) {
				content += '<div class="col-md-4">';
				content += '<div class="panel panel-default">';
				content += '<div class="panel-body">';
				content += '<a href="' + article.link + '" target="_blank">' + article.title + '</a>';
				content += '</div>';
				content += '</div>';
				content += '</div>';
			});
			content += '</div>';
		} else {
			content += '<p>No related articles found.</p>';
		}
		
		// Update the dialog content
		$('#aiAnalysisContent').html(content);
	}).fail(function() {
		$('#aiAnalysisContent').html('<div class="alert alert-danger">Failed to load AI analysis data.</div>');
	});
};

// Setup interaction dashboard
JBA.aiAnalysis.setupInteractionDashboard = function() {
	// Check if we're on the interaction dashboard page
	if($('#interactionDashboard').length === 0) {
		return;
	}
	
	// Load interaction data
	$.getJSON('/api/interaction-analysis', function(data) {
		// Create charts
		JBA.aiAnalysis.createInteractionTrendChart(data.interactionTrend);
		JBA.aiAnalysis.createTopItemsChart(data.topItems);
		JBA.aiAnalysis.createUserActivityChart(data.userActivity);
	});
};

// Create interaction trend chart
JBA.aiAnalysis.createInteractionTrendChart = function(data) {
	var ctx = document.getElementById('interactionTrendChart').getContext('2d');
	var chart = new Chart(ctx, {
		type: 'line',
		data: {
			labels: data.labels,
			datasets: [
				{
					label: 'Likes',
					data: data.likes,
					borderColor: '#28a745',
					backgroundColor: 'rgba(40, 167, 69, 0.1)',
					fill: true
				},
				{
					label: 'Comments',
					data: data.comments,
					borderColor: '#17a2b8',
					backgroundColor: 'rgba(23, 162, 184, 0.1)',
					fill: true
				},
				{
					label: 'Shares',
					data: data.shares,
					borderColor: '#007bff',
					backgroundColor: 'rgba(0, 123, 255, 0.1)',
					fill: true
				}
			]
		},
		options: {
			responsive: true,
			maintainAspectRatio: false,
			scales: {
				yAxes: [{
					beginAtZero: true
				}]
			}
		}
	});
};

// Create top items chart
JBA.aiAnalysis.createTopItemsChart = function(data) {
	var ctx = document.getElementById('topItemsChart').getContext('2d');
	var chart = new Chart(ctx, {
		type: 'bar',
		data: {
			labels: data.titles,
			datasets: [
				{
					label: 'Interactions',
					data: data.interactionCounts,
					backgroundColor: '#ffc107'
				}
			]
		},
		options: {
			responsive: true,
			maintainAspectRatio: false,
			scales: {
				yAxes: [{
					beginAtZero: true
				}]
			},
			plugins: {
				legend: {
					position: 'top'
				},
				title: {
					display: true,
					text: 'Top 10 Most Interacted Items'
				}
			}
		}
	});
};

// Create user activity chart
JBA.aiAnalysis.createUserActivityChart = function(data) {
	var ctx = document.getElementById('userActivityChart').getContext('2d');
	var chart = new Chart(ctx, {
		type: 'pie',
		data: {
			labels: data.activityTypes,
			datasets: [
				{
					label: 'User Activity',
					data: data.activityCounts,
					backgroundColor: [
						'rgba(255, 99, 132, 0.6)',
						'rgba(54, 162, 235, 0.6)',
						'rgba(255, 205, 86, 0.6)',
						'rgba(75, 192, 192, 0.6)',
						'rgba(153, 102, 255, 0.6)',
						'rgba(255, 159, 64, 0.6)'
					]
				}
			]
		},
		options: {
			responsive: true,
			maintainAspectRatio: false,
			plugins: {
				legend: {
					position: 'top'
				},
				title: {
					display: true,
					text: 'User Activity Distribution'
				}
			}
		}
	});
};

// Initialize when document is ready
$(document).ready(function() {
	JBA.aiAnalysis.init();
});