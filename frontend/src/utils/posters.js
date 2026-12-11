const posters = import.meta.glob('../assets/posters/*.svg', { eager: true, query: '?url', import: 'default' });
const banners = import.meta.glob('../assets/banners/*.svg', { eager: true, query: '?url', import: 'default' });

export const posterFor = (name) => posters[`../assets/posters/${name}`] ?? posters['../assets/posters/placeholder.svg'];
export const bannerFor = (name) => banners[`../assets/banners/${name}`] ?? posterFor(name);
