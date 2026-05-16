# TravelPlanner

TravelPlanner is an Android application designed to help users organize and manage their trips in a simple and convenient way.

The app allows users to create trips, automatically generate trip days based on selected dates, manage daily itineraries, create task lists, upload files and images, and share trips with other registered users.

## Main Features

- User login and authentication
- Create and manage trips
- Automatic day creation according to trip start and end dates
- Daily itinerary planning
- Task management for each trip
- Upload images and files
- View uploaded files
- Share trips with other users by email
- Read-only mode for shared users
- Firebase-based data persistence

## Technologies Used

- Kotlin
- Android Studio
- Firebase Authentication
- Firebase Firestore
- Firebase Storage
- FirebaseUI Auth
- Glide
- Material Design Components
- RecyclerView
- View Binding

## Project Structure

The project is divided into several packages:

- `model` - contains the data models used by the app
- `repository` - contains Firebase and database logic
- `adapters` - contains RecyclerView adapters
- `interfaces` - contains callback interfaces
- `utilities` - contains constants and helper classes

## Main Screens

- Login screen
- My Trips screen
- Add Trip screen
- Trip Menu screen
- Days screen
- Itinerary screen
- Tasks screen
- Files screen
- Storage / Upload screen
- Share Trip screen

## Firebase Usage

The app uses Firebase as the backend.

### Firebase Authentication

Used for user login and identifying the current user.

### Firebase Firestore

Used to store:

- users
- trips
- days
- itinerary activities
- tasks
- file metadata
- shared trip permissions

### Firebase Storage

Used to upload and store images and files connected to trips.

## Sharing System

Trip owners can share a trip with another registered user by email.

Shared users can view the shared trip, including:

- trip days
- itinerary activities
- tasks
- uploaded files

Shared users have read-only permissions and cannot edit the trip content.

## Validation

The app includes input validation, for example:

- Required trip name
- Required start and end dates
- Date format validation
- End date cannot be before start date
- Required activity fields where needed

## Known Limitations
The app currently does not include full edit/delete functionality for all items.

The app focuses on core trip planning, sharing, and Firebase integration.
