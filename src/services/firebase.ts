import { initializeApp } from 'firebase/app';
import {
  getAuth,
  createUserWithEmailAndPassword,
  signInWithEmailAndPassword,
  signInWithPopup,
  GoogleAuthProvider,
  sendPasswordResetEmail,
  updateProfile,
  updatePassword,
  signOut,
  onAuthStateChanged,
  User,
} from 'firebase/auth';
import {
  getFirestore,
  doc,
  getDoc,
  getDocFromServer,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  getDocs,
  onSnapshot,
  serverTimestamp,
  increment,
  query,
  orderBy,
  Timestamp,
} from 'firebase/firestore';
import firebaseConfig from '../../firebase-applet-config.json';
import { STITCH_IMAGES } from '../data/recipes';
import { ChatMessage, Recipe, UserProfile } from '../types/cookly';

const app = initializeApp(firebaseConfig);
export const db = getFirestore(app, firebaseConfig.firestoreDatabaseId);
export const auth = getAuth(app);
const googleProvider = new GoogleAuthProvider();

export enum OperationType {
  CREATE = 'create',
  UPDATE = 'update',
  DELETE = 'delete',
  LIST = 'list',
  GET = 'get',
  WRITE = 'write',
}

export interface FirestoreErrorInfo {
  error: string;
  operationType: OperationType;
  path: string | null;
  authInfo: {
    userId?: string | null;
    email?: string | null;
    emailVerified?: boolean | null;
    isAnonymous?: boolean | null;
    tenantId?: string | null;
    providerInfo?: Array<{
      providerId?: string | null;
      email?: string | null;
    }>;
  };
}

export function handleFirestoreError(error: unknown, operationType: OperationType, path: string | null): never {
  const errInfo: FirestoreErrorInfo = {
    error: error instanceof Error ? error.message : String(error),
    authInfo: {
      userId: auth.currentUser?.uid,
      email: auth.currentUser?.email,
      emailVerified: auth.currentUser?.emailVerified,
      isAnonymous: auth.currentUser?.isAnonymous,
      tenantId: auth.currentUser?.tenantId,
      providerInfo:
        auth.currentUser?.providerData?.map((provider) => ({
          providerId: provider.providerId,
          email: provider.email,
        })) || [],
    },
    operationType,
    path,
  };
  console.error('Firestore Error:', JSON.stringify(errInfo));
  throw new Error(JSON.stringify(errInfo));
}

export async function testFirestoreConnection(): Promise<boolean> {
  try {
    await getDocFromServer(doc(db, 'test', 'connection'));
    return true;
  } catch (error) {
    if (error instanceof Error && error.message.includes('the client is offline')) {
      console.error('Firestore offline — please check your Firebase configuration.');
    }
    return false;
  }
}

export function mapAuthErrorMessage(err: unknown): string {
  const code = (err as { code?: string })?.code || '';
  switch (code) {
    case 'auth/operation-not-allowed':
      return 'Email/Password sign-in is not yet enabled in Firebase Console for cookly-aebcb. Enable it under Authentication -> Sign-in method, or use Google Sign-In.';
    case 'auth/email-already-in-use':
      return 'An account with this email already exists. Try logging in instead.';
    case 'auth/invalid-credential':
    case 'auth/wrong-password':
    case 'auth/user-not-found':
      return 'Invalid email or password. Please check your credentials and try again.';
    case 'auth/weak-password':
      return 'Password should be at least 8 characters.';
    case 'auth/too-many-requests':
      return 'Too many attempts. Please wait a moment before trying again.';
    case 'auth/network-request-failed':
      return 'Network error while connecting to Firebase Authentication.';
    case 'auth/requires-recent-login':
      return 'For security, please log out and log back in before changing your password.';
    case 'auth/popup-closed-by-user':
      return 'Sign-in window was closed before completing authentication.';
    default:
      return err instanceof Error ? err.message : 'Authentication failed. Please try again.';
  }
}

function buildDisplayNameFromEmail(email: string): string {
  const local = email.split('@')[0] || 'Chef';
  return local
    .split(/[._-]+/)
    .filter(Boolean)
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
    .join(' ');
}

export async function ensureUserProfileDoc(user: User, preferredName?: string): Promise<UserProfile> {
  const userPath = `users/${user.uid}`;
  const ref = doc(db, 'users', user.uid);
  try {
    const snap = await getDoc(ref);
    if (snap.exists()) {
      const data = snap.data();
      const createdAtTs = data.createdAt as Timestamp | undefined;
      const year = createdAtTs?.toDate ? String(createdAtTs.toDate().getFullYear()) : '2025';
      return {
        uid: user.uid,
        email: String(data.email || user.email || ''),
        displayName: String(data.displayName || user.displayName || buildDisplayNameFromEmail(user.email || '')),
        avatarUrl: String(data.avatarUrl || user.photoURL || STITCH_IMAGES.avatarMaya),
        onboardingCompleted: Boolean(data.onboardingCompleted),
        aiGuidesCooked: Number(data.aiGuidesCooked || 0),
        memberSince: year,
      };
    }

    const displayName =
      preferredName?.trim() || user.displayName || buildDisplayNameFromEmail(user.email || 'chef@cookly.app');
    const avatarUrl = user.photoURL || STITCH_IMAGES.avatarMaya;
    const payload = {
      uid: user.uid,
      email: user.email || '',
      displayName,
      avatarUrl,
      onboardingCompleted: false,
      aiGuidesCooked: 0,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    };
    await setDoc(ref, payload);
    return {
      uid: user.uid,
      email: payload.email,
      displayName,
      avatarUrl,
      onboardingCompleted: false,
      aiGuidesCooked: 0,
      memberSince: String(new Date().getFullYear()),
    };
  } catch (error) {
    handleFirestoreError(error, OperationType.WRITE, userPath);
  }
}

export async function registerWithEmail(email: string, password: string, displayName?: string): Promise<UserProfile> {
  const cred = await createUserWithEmailAndPassword(auth, email.trim(), password);
  const resolvedName = displayName?.trim() || buildDisplayNameFromEmail(email);
  await updateProfile(cred.user, {
    displayName: resolvedName,
    photoURL: STITCH_IMAGES.avatarMaya,
  });
  return ensureUserProfileDoc(cred.user, resolvedName);
}

export async function loginWithEmail(email: string, password: string): Promise<UserProfile> {
  const cred = await signInWithEmailAndPassword(auth, email.trim(), password);
  return ensureUserProfileDoc(cred.user);
}

export async function loginWithGoogle(): Promise<UserProfile> {
  const cred = await signInWithPopup(auth, googleProvider);
  return ensureUserProfileDoc(cred.user);
}

export async function sendPasswordReset(email: string): Promise<void> {
  await sendPasswordResetEmail(auth, email.trim());
}

export async function logoutFirebase(): Promise<void> {
  await signOut(auth);
}

export async function markOnboardingCompleted(uid: string): Promise<void> {
  const userPath = `users/${uid}`;
  try {
    await updateDoc(doc(db, 'users', uid), {
      onboardingCompleted: true,
      updatedAt: serverTimestamp(),
    });
  } catch (error) {
    handleFirestoreError(error, OperationType.UPDATE, userPath);
  }
}

export async function updateUserProfileDetails(
  uid: string,
  updates: { displayName: string; avatarUrl: string }
): Promise<void> {
  const userPath = `users/${uid}`;
  if (auth.currentUser) {
    await updateProfile(auth.currentUser, {
      displayName: updates.displayName.trim(),
      photoURL: updates.avatarUrl,
    });
  }
  try {
    await updateDoc(doc(db, 'users', uid), {
      displayName: updates.displayName.trim(),
      avatarUrl: updates.avatarUrl,
      updatedAt: serverTimestamp(),
    });
  } catch (error) {
    handleFirestoreError(error, OperationType.UPDATE, userPath);
  }
}

export async function changeFirebasePassword(newPassword: string): Promise<void> {
  if (!auth.currentUser) {
    throw new Error('No authenticated user found.');
  }
  await updatePassword(auth.currentUser, newPassword);
}

export async function incrementAiGuidesCooked(uid: string): Promise<void> {
  const userPath = `users/${uid}`;
  try {
    await updateDoc(doc(db, 'users', uid), {
      aiGuidesCooked: increment(1),
      updatedAt: serverTimestamp(),
    });
  } catch (error) {
    handleFirestoreError(error, OperationType.UPDATE, userPath);
  }
}

export function subscribeSavedRecipes(
  uid: string,
  onData: (recipes: Recipe[]) => void,
  onError?: (err: Error) => void
): () => void {
  const path = `users/${uid}/savedRecipes`;
  const q = query(collection(db, 'users', uid, 'savedRecipes'), orderBy('savedAt', 'desc'));
  return onSnapshot(
    q,
    (snapshot) => {
      const items: Recipe[] = snapshot.docs.map((d) => {
        const data = d.data();
        return {
          id: String(data.recipeId || d.id),
          title: String(data.title || ''),
          description: String(data.description || ''),
          category: String(data.category || 'Global Cuisine'),
          cuisine: String(data.category || 'Global'),
          imageUrl: String(data.imageUrl || ''),
          prepTimeMinutes: Number(data.prepTimeMinutes ?? 10),
          cookTimeMinutes: Number(data.cookTimeMinutes ?? 20),
          difficulty: (data.difficulty as Recipe['difficulty']) || 'Medium',
          servings: Number(data.servings ?? 4),
          tags: [],
          ingredients: Array.isArray(data.ingredients) ? data.ingredients : [],
          steps: Array.isArray(data.instructions) ? data.instructions : [],
        };
      });
      onData(items);
    },
    (error) => {
      if (onError) onError(error);
      else handleFirestoreError(error, OperationType.LIST, path);
    }
  );
}

export async function saveRecipeToFirestore(uid: string, recipe: Recipe): Promise<void> {
  const safeId = recipe.id.replace(/[^a-zA-Z0-9_-]/g, '_').slice(0, 128);
  const path = `users/${uid}/savedRecipes/${safeId}`;
  try {
    await setDoc(doc(db, 'users', uid, 'savedRecipes', safeId), {
      recipeId: safeId,
      userId: uid,
      title: recipe.title.slice(0, 160),
      description: recipe.description.slice(0, 1000),
      category: recipe.category.slice(0, 64),
      imageUrl: recipe.imageUrl.slice(0, 1000),
      prepTimeMinutes: Math.max(0, Math.round(recipe.prepTimeMinutes)),
      cookTimeMinutes: Math.max(0, Math.round(recipe.cookTimeMinutes)),
      difficulty: recipe.difficulty,
      servings: Math.max(1, Math.min(50, Math.round(recipe.servings))),
      ingredients: recipe.ingredients.slice(0, 50),
      instructions: recipe.steps.slice(0, 30),
      savedAt: serverTimestamp(),
    });
  } catch (error) {
    handleFirestoreError(error, OperationType.WRITE, path);
  }
}

export async function removeSavedRecipeFromFirestore(uid: string, recipeId: string): Promise<void> {
  const safeId = recipeId.replace(/[^a-zA-Z0-9_-]/g, '_').slice(0, 128);
  const path = `users/${uid}/savedRecipes/${safeId}`;
  try {
    await deleteDoc(doc(db, 'users', uid, 'savedRecipes', safeId));
  } catch (error) {
    handleFirestoreError(error, OperationType.DELETE, path);
  }
}

export async function clearAllSavedRecipesFromFirestore(uid: string): Promise<void> {
  const path = `users/${uid}/savedRecipes`;
  try {
    const snap = await getDocs(collection(db, 'users', uid, 'savedRecipes'));
    await Promise.all(snap.docs.map((d) => deleteDoc(d.ref)));
  } catch (error) {
    handleFirestoreError(error, OperationType.DELETE, path);
  }
}

export async function saveConversationMessage(
  uid: string,
  recipeId: string,
  recipeTitle: string,
  message: ChatMessage
): Promise<void> {
  const safeConvId = `${uid}_${recipeId}`.replace(/[^a-zA-Z0-9_-]/g, '_').slice(0, 128);
  const convPath = `conversations/${safeConvId}`;
  const convRef = doc(db, 'conversations', safeConvId);
  try {
    const convSnap = await getDoc(convRef);
    if (!convSnap.exists()) {
      await setDoc(convRef, {
        conversationId: safeConvId,
        userId: uid,
        recipeId: recipeId.replace(/[^a-zA-Z0-9_-]/g, '_').slice(0, 128),
        recipeTitle: recipeTitle.slice(0, 160),
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    } else {
      await updateDoc(convRef, { updatedAt: serverTimestamp() });
    }

    const msgId = message.id.replace(/[^a-zA-Z0-9_-]/g, '_').slice(0, 128);
    await setDoc(doc(db, 'conversations', safeConvId, 'messages', msgId), {
      messageId: msgId,
      conversationId: safeConvId,
      userId: uid,
      role: message.role,
      text: message.text.slice(0, 4000),
      createdAt: serverTimestamp(),
    });
  } catch (error) {
    handleFirestoreError(error, OperationType.WRITE, convPath);
  }
}

export async function getAuthBearerToken(): Promise<string | null> {
  if (!auth.currentUser) return null;
  try {
    return await auth.currentUser.getIdToken();
  } catch {
    return null;
  }
}

export { onAuthStateChanged };
export type { User };
