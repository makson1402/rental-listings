// Listing details page: shows one listing with its photos and, if allowed, the landlord's contact details.

const listingId = getQueryParam('id');

const detailsContainer = document.getElementById('listing-details');
const actions = document.getElementById('listing-actions');
const editLink = document.getElementById('edit-link');
const deleteButton = document.getElementById('delete-button');
const messageBox = document.getElementById('message');

async function loadListing() {
    if (!listingId) {
        showMessage(messageBox, 'No listing selected.', 'error');
        return;
    }
    try {
        const [listing, photos] = await Promise.all([
            apiRequest(`/listings/${listingId}`),
            apiRequest(`/listings/${listingId}/photos`)
        ]);
        renderListing(listing, photos);
    } catch (error) {
        showMessage(messageBox, error.message, 'error');
    }
}

function renderListing(listing, photos) {
    document.title = `${listing.city}, ${listing.address} – Rental Listings`;

    detailsContainer.innerHTML = `
        <h1>${escapeHtml(listing.city)}, ${escapeHtml(listing.address)}</h1>
        <p class="price large">${listing.price} PLN / month</p>
        <div class="gallery">${createGallery(photos)}</div>
        ${createHiddenPhotosNote(photos.length, listing.totalPhotos)}

        <div class="details-layout">
            <section class="panel">
                <h2>Details</h2>
                <ul class="facts">
                    <li><span>Rooms</span>${listing.rooms}</li>
                    <li><span>Area</span>${listing.area} m²</li>
                    <li><span>Parking</span>${listing.parking ? 'Yes' : 'No'}</li>
                </ul>
                <p class="description">${escapeHtml(listing.description)}</p>
            </section>

            <aside class="panel">
                <h2>Contact the landlord</h2>
                ${createContactSection(listing.contact)}
            </aside>
        </div>`;

    // Only the owner of the listing can edit or delete it
    const session = getSession();
    if (session && session.userId === listing.ownerId) {
        editLink.href = `listing-form.html?id=${listing.id}`;
        actions.hidden = false;
    }
}

function createGallery(photos) {
    if (photos.length === 0) {
        return '<div class="no-photo">No photos yet</div>';
    }
    return photos
        .map(photo => `<img src="${escapeHtml(photo.url)}" alt="Apartment photo">`)
        .join('');
}

/** Visitors see only the first photos; tell them how many more there are. */
function createHiddenPhotosNote(visiblePhotos, totalPhotos) {
    if (visiblePhotos >= totalPhotos) {
        return '';
    }
    return `<p class="notice"><a href="login.html">Log in</a> to see all ${totalPhotos} photos.</p>`;
}

/** The server sends contact details only to users who are allowed to see them. */
function createContactSection(contact) {
    if (contact) {
        return `
            <p><strong>${escapeHtml(contact.firstName)} ${escapeHtml(contact.lastName)}</strong></p>
            <p>Phone: <a href="tel:${escapeHtml(contact.phone)}">${escapeHtml(contact.phone)}</a></p>
            <p>Email: <a href="mailto:${escapeHtml(contact.email)}">${escapeHtml(contact.email)}</a></p>`;
    }
    if (isLoggedIn()) {
        return '<p class="notice">Contact details are visible to users looking for an apartment.</p>';
    }
    return '<p class="notice"><a href="login.html">Log in</a> to see the landlord\'s contact details.</p>';
}

deleteButton.addEventListener('click', async () => {
    if (!confirm('Delete this listing? This cannot be undone.')) {
        return;
    }
    try {
        await apiRequest(`/listings/${listingId}`, { method: 'DELETE' });
        window.location.href = 'index.html?mine=1';
    } catch (error) {
        showMessage(messageBox, error.message, 'error');
    }
});

loadListing();