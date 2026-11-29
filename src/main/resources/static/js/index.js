// Listings page: shows listings and filters them.
// Visitors can filter by city only; logged-in users get all filters.
// Landlords can open "My listings" (index.html?mine=1).

const FILTER_FIELDS = ['city', 'minPrice', 'maxPrice', 'minRooms', 'maxRooms', 'minArea', 'maxArea', 'parking'];

const filterForm = document.getElementById('filter-form');
const advancedFilters = document.getElementById('advanced-filters');
const guestFilterNote = document.getElementById('guest-filter-note');
const clearFilterButton = document.getElementById('clear-filter');
const listingsContainer = document.getElementById('listings');
const messageBox = document.getElementById('message');
const pageTitle = document.getElementById('page-title');
const landlordTools = document.getElementById('landlord-tools');
const exportButton = document.getElementById('export-button');
const importFileInput = document.getElementById('import-file');

const showOnlyMyListings = getQueryParam('mine') !== null && hasRole('LANDLORD');

function setUpPage() {
    if (isLoggedIn()) {
        advancedFilters.hidden = false;
    } else {
        guestFilterNote.hidden = false;
    }
    if (showOnlyMyListings) {
        pageTitle.textContent = 'My listings';
        landlordTools.hidden = false;
    }
}

filterForm.addEventListener('submit', event => {
    event.preventDefault();
    loadListings();
});

clearFilterButton.addEventListener('click', () => {
    filterForm.reset();
    loadListings();
});

/** Builds the query string from the filled-in filters, e.g. ?city=Lublin&minPrice=1500 */
function buildQuery() {
    const params = new URLSearchParams();
    for (const fieldName of FILTER_FIELDS) {
        const value = filterForm.elements[fieldName].value.trim();
        if (value !== '') {
            params.append(fieldName, value);
        }
    }
    if (showOnlyMyListings) {
        params.append('ownerId', getSession().userId);
    }
    const query = params.toString();
    return query ? `?${query}` : '';
}

async function loadListings() {
    try {
        const listings = await apiRequest(`/listings${buildQuery()}`);
        await renderListings(listings);
        messageBox.hidden = true;
    } catch (error) {
        showMessage(messageBox, error.message, 'error');
    }
}

async function renderListings(listings) {
    if (listings.length === 0) {
        const emptyText = showOnlyMyListings
            ? 'You have no listings yet. <a href="listing-form.html">Add your first listing</a>.'
            : 'No listings found.';
        listingsContainer.innerHTML = `<p class="empty">${emptyText}</p>`;
        return;
    }
    const cards = await Promise.all(listings.map(createListingCard));
    listingsContainer.innerHTML = cards.join('');
}

/** Builds the HTML of one listing card, using the first photo as the cover. */
async function createListingCard(listing) {
    const photos = await apiRequest(`/listings/${listing.id}/photos`);
    const cover = photos.length > 0
        ? `<img src="${escapeHtml(photos[0].url)}" alt="Apartment photo">`
        : '<div class="no-photo">No photo</div>';

    return `
        <a class="card" href="listing.html?id=${listing.id}">
            ${cover}
            <div class="card-body">
                <p class="price">${listing.price} PLN / month</p>
                <h3>${escapeHtml(listing.city)}, ${escapeHtml(listing.address)}</h3>
                <p class="details">
                    ${listing.rooms} rooms · ${listing.area} m²${listing.parking ? ' · parking' : ''}
                </p>
            </div>
        </a>`;
}
// ===== JSON export and import (landlords only) =====

exportButton.addEventListener('click', async () => {
    try {
        const listingsFile = await apiRequest('/listings/export');
        downloadJson(listingsFile, 'my-listings.json');
    } catch (error) {
        showMessage(messageBox, error.message, 'error');
    }
});

importFileInput.addEventListener('change', async () => {
    const file = importFileInput.files[0];
    if (!file) {
        return;
    }
    try {
        const listingsFile = JSON.parse(await file.text());
        const result = await apiRequest('/listings/import', {
            method: 'POST',
            body: JSON.stringify(listingsFile)
        });
        await loadListings();
        showMessage(messageBox, `Imported ${result.importedCount} listing(s).`, 'success');
    } catch (error) {
        const errorText = error instanceof SyntaxError ? 'The selected file is not valid JSON.' : error.message;
        showMessage(messageBox, errorText, 'error');
    } finally {
        importFileInput.value = ''; // allows choosing the same file again
    }
});

/** Saves data as a .json file on the user's computer. */
function downloadJson(data, fileName) {
    const file = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
    const fileUrl = URL.createObjectURL(file);
    const link = document.createElement('a');
    link.href = fileUrl;
    link.download = fileName;
    link.click();
    URL.revokeObjectURL(fileUrl);
}
setUpPage();
loadListings();