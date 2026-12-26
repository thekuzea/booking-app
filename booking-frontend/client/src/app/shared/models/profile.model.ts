export interface ProfileRegistration {
  username: string;
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  confirmPassword: string;
  phoneNumber: string;
}

export interface Profile {
  username: string;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
  role: string;
}

export interface ProfileSummary {
  username: string;
  firstName: string;
  lastName: string;
  role: string;
}
