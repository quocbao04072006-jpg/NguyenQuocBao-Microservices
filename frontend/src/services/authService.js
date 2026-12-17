const mockUser = {
  id: 1,
  username: 'admin',
  fullName: 'Nguyễn Quốc Bảo',
  role: 'Admin'
};

export function getCurrentUser() {
  return mockUser;
}
