document.addEventListener('DOMContentLoaded', function () {
    // 1. Theme Toggler
    initTheme();

    // 2. Initialize Weather Chart
    let weatherChart = null;

    // 3. Search Handle
    const searchForm = document.getElementById('searchForm');
    if (searchForm) {
        searchForm.addEventListener('submit', function (e) {
            e.preventDefault();
            const cityInput = document.getElementById('cityInput').value;
            if (cityInput.trim()) {
                fetchWeather(cityInput);
            }
        });
    }

    // 4. Default Search on Dashboard load (if favorites exist, search the first one, else London)
    const dashboardCheck = document.getElementById('weatherDisplaySection');
    if (dashboardCheck) {
        const favoriteItems = document.querySelectorAll('.favorite-item-click');
        if (favoriteItems.length > 0) {
            fetchWeather(favoriteItems[0].dataset.city);
        } else {
            fetchWeather('London');
        }
    }
});

// Theme Management
function initTheme() {
    const savedTheme = localStorage.getItem('theme') || 'dark';
    setTheme(savedTheme);

    const themeToggle = document.getElementById('themeToggle');
    if (themeToggle) {
        themeToggle.addEventListener('click', function () {
            const currentTheme = document.body.classList.contains('dark-theme') ? 'dark' : 'light';
            const newTheme = currentTheme === 'dark' ? 'light' : 'dark';
            setTheme(newTheme);
        });
    }
}

function setTheme(theme) {
    const themeToggle = document.getElementById('themeToggle');
    if (theme === 'dark') {
        document.body.classList.remove('light-theme');
        document.body.classList.add('dark-theme');
        if (themeToggle) themeToggle.innerHTML = '☀️ Light Mode';
        localStorage.setItem('theme', 'dark');
    } else {
        document.body.classList.remove('dark-theme');
        document.body.classList.add('light-theme');
        if (themeToggle) themeToggle.innerHTML = '🌙 Dark Mode';
        localStorage.setItem('theme', 'light');
    }
}

// Fetch Weather Details (AJAX)
function fetchWeather(city) {
    const spinner = document.getElementById('loadingSpinner');
    const displaySection = document.getElementById('weatherDisplaySection');
    const errorMessage = document.getElementById('searchErrorMessage');
    
    if (spinner) spinner.classList.remove('d-none');
    if (displaySection) displaySection.classList.add('opacity-50');
    if (errorMessage) errorMessage.classList.add('d-none');

    fetch(`/weather/search?city=${encodeURIComponent(city)}`)
        .then(response => {
            if (!response.ok) {
                throw new Error('City not found or API failure');
            }
            return response.json();
        })
        .then(data => {
    updateWeatherUI(data);

    // Load 5 day forecast
    loadForecast(city);

    if (spinner) spinner.classList.add('d-none');
    if (displaySection) displaySection.classList.remove('opacity-50', 'd-none');
})
        .catch(err => {
            console.error(err);
            if (spinner) spinner.classList.add('d-none');
            if (errorMessage) {
                errorMessage.textContent = err.message || 'Failed to fetch weather data.';
                errorMessage.classList.remove('d-none');
            }
            if (displaySection) displaySection.classList.remove('opacity-50');
        });
}

// Update the Dashboard UI components
function updateWeatherUI(data) {
    document.getElementById('cityNameText').textContent = data.cityName;
    document.getElementById('tempVal').textContent = Math.round(data.temperature);
    document.getElementById('weatherDescText').textContent = data.description;
    
    // Set OpenWeatherMap icon
    const iconUrl = `https://openweathermap.org/img/wn/${data.icon}@2x.png`;
    document.getElementById('weatherIconImg').src = iconUrl;
    
    document.getElementById('humidityVal').textContent = data.humidity + '%';
    document.getElementById('windVal').textContent = Math.round(data.windSpeed) + ' km/h';
    document.getElementById('pressureVal').textContent = data.pressure + ' hPa';
    document.getElementById('visibilityVal').textContent = (data.visibility / 1000).toFixed(1) + ' km';
    
    // Formatting sunrise and sunset
    document.getElementById('sunriseVal').textContent = formatUnixTime(data.sunrise);
    document.getElementById('sunsetVal').textContent = formatUnixTime(data.sunset);
    
    // Format last updated
    const lastUpdated = new Date(data.lastUpdatedTime);
    document.getElementById('updateTimeText').textContent = lastUpdated.toLocaleTimeString();

    // Favorite Button Status
    const favStar = document.getElementById('favoriteStarIcon');
    if (favStar) {
        favStar.dataset.city = data.cityName;
        if (data.favorite) {
            favStar.classList.add('active');
            favStar.innerHTML = '★';
        } else {
            favStar.classList.remove('active');
            favStar.innerHTML = '☆';
        }
    }

    // Load safety alerts
    const alertsContainer = document.getElementById('alertsContainer');
    if (alertsContainer) {
        alertsContainer.innerHTML = '';
        if (data.activeAlerts && data.activeAlerts.length > 0) {
            data.activeAlerts.forEach(alert => {
                const badge = document.createElement('span');
                badge.className = alert.includes('Heavy') || alert.includes('Heat') || alert.includes('Thunder') ? 
                    'alert-badge alert-badge-danger' : 'alert-badge alert-badge-warning';
                badge.textContent = alert;
                alertsContainer.appendChild(badge);
            });
        } else {
            alertsContainer.innerHTML = '<p class="text-success m-0"><i class="bi bi-shield-check"></i> No active warnings for this region.</p>';
        }
    }

    // Load AI advisory messages
    const advisoriesContainer = document.getElementById('advisoriesContainer');
    if (advisoriesContainer) {
        advisoriesContainer.innerHTML = '';
        if (data.advisories && data.advisories.length > 0) {
            data.advisories.forEach(adv => {
                const div = document.createElement('div');
                div.className = 'advisory-item';
                div.textContent = adv;
                advisoriesContainer.appendChild(div);
            });
        } else {
            advisoriesContainer.innerHTML = '<p class="text-muted">No specific advisories available.</p>';
        }
    }
    // Load Farmer Advisory
const farmerContainer =
    document.getElementById('farmerAdviceContainer');

if (farmerContainer) {
    farmerContainer.innerHTML = '';

    if (data.farmerAdvice &&
        data.farmerAdvice.length > 0) {

        data.farmerAdvice.forEach(advice => {
            const div =
                document.createElement('div');

            div.className =
                'alert alert-success mb-2';

            div.innerHTML =
                `🌱 ${advice}`;

            farmerContainer.appendChild(div);
        });

    } else {

        farmerContainer.innerHTML =
            '<p class="text-muted">No farmer advice available.</p>';
    }
}

    // Refresh charts
    renderWeatherTrends(data.temperature, data.humidity);
}

// Format Epoch Unix timestamp to standard HH:MM AM/PM
function formatUnixTime(unixTimestamp) {
    const date = new Date(unixTimestamp * 1000);
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}

// Toggle Favorite Status
function toggleFavoriteCity() {
    const favStar = document.getElementById('favoriteStarIcon');
    if (!favStar) return;
    
    const city = favStar.dataset.city;
    if (!city) return;

    fetch(`/weather/favorite/toggle?city=${encodeURIComponent(city)}`, {
        method: 'POST'
    })
    .then(res => res.json())
    .then(data => {
        if (data.isFavorite) {
            favStar.classList.add('active');
            favStar.innerHTML = '★';
        } else {
            favStar.classList.remove('active');
            favStar.innerHTML = '☆';
        }
        // If we are on favorites list page, reload. Otherwise list is static until page reload.
        const favPage = document.getElementById('favoritesPageContainer');
        if (favPage) {
            window.location.reload();
        }
    })
    .catch(err => console.error('Error toggling favorite:', err));
}

// Clear Search History list
function clearAllHistory() {
    if (confirm('Are you sure you want to clear your search history?')) {
        fetch('/api/history/clear', {
            method: 'POST'
        })
        .then(res => res.json())
        .then(() => {
            window.location.reload();
        })
        .catch(err => console.error('Error clearing history:', err));
    }
}

// Delete separate history item
function deleteHistoryItem(id) {
    fetch(`/weather/history/delete/${id}`, {
        method: 'POST'
    })
    .then(res => {
        if (res.ok) {
            const row = document.getElementById(`history-row-${id}`);
            if (row) row.remove();
        } else {
            alert('Failed to delete history item');
        }
    })
    .catch(err => console.error('Error deleting history item:', err));
}

// Render chart visualization (using Chart.js in Thymeleaf templates)
let weatherChartInstance = null;
function renderWeatherTrends(baseTemp, baseHumidity) {
    const ctx = document.getElementById('weatherTrendsChart');
    if (!ctx) return;

    // Generate simulated 24 hour trend forecast
    const hours = [];
    const tempData = [];
    const humidityData = [];

    const currentHour = new Date().getHours();
    for (let i = 0; i < 8; i++) {
        const hr = (currentHour + i * 3) % 24;
        hours.push(`${hr}:00`);

        // Temperature peaks mid afternoon, lowest early morning
        const hourFactor = Math.sin(((hr - 6) / 24) * 2 * Math.PI); 
        tempData.push(Number((baseTemp + hourFactor * 4).toFixed(1)));
        
        // Humidity is inverse to temperature
        humidityData.push(Math.min(100, Math.max(10, Math.round(baseHumidity - hourFactor * 15))));
    }

    if (weatherChartInstance) {
        weatherChartInstance.destroy();
    }

    weatherChartInstance = new Chart(ctx, {
        type: 'line',
        data: {
            labels: hours,
            datasets: [
                {
                    label: 'Temperature (°C)',
                    data: tempData,
                    borderColor: '#3b82f6',
                    backgroundColor: 'rgba(59, 130, 246, 0.1)',
                    tension: 0.3,
                    yAxisID: 'y'
                },
                {
                    label: 'Humidity (%)',
                    data: humidityData,
                    borderColor: '#10b981',
                    backgroundColor: 'rgba(16, 185, 129, 0.1)',
                    tension: 0.3,
                    yAxisID: 'y1'
                }
            ]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: {
                    labels: {
                        color: document.body.classList.contains('dark-theme') ? '#f8fafc' : '#1e293b'
                    }
                }
            },
            scales: {
                x: {
                    grid: {
                        color: 'rgba(255, 255, 255, 0.05)'
                    },
                    ticks: {
                        color: document.body.classList.contains('dark-theme') ? '#94a3b8' : '#64748b'
                    }
                },
                y: {
                    type: 'linear',
                    display: true,
                    position: 'left',
                    grid: {
                        color: 'rgba(255, 255, 255, 0.05)'
                    },
                    ticks: {
                        color: '#3b82f6'
                    },
                    title: {
                        display: true,
                        text: 'Temperature (°C)',
                        color: '#3b82f6'
                    }
                },
                y1: {
                    type: 'linear',
                    display: true,
                    position: 'right',
                    grid: {
                        drawOnChartArea: false // only want grid lines for main y axis
                    },
                    ticks: {
                        color: '#10b981'
                    },
                    title: {
                        display: true,
                        text: 'Humidity (%)',
                        color: '#10b981'
                    }
                }
            }
        }
    });
}
